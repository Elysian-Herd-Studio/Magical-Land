"""Bake a Mare_Rig clip to a Bedrock animation file. Run in Maya's Python tab."""

import json
import math
import os
from pathlib import Path
import tempfile

from maya import cmds
from maya.api import OpenMaya as om


WING_GROUPS = {"Opend", "Closed"}
FACE_REST = {"CommonFace": [1, 1, 1], "close": [0, 0, 0], "Smeile": [0, 0, 0]}


def _rig_root():
    roots = cmds.ls("*.mareRigVersion", objectsOnly=True, recursive=True, long=True) or []
    if len(roots) > 1:
        selected = cmds.ls(selection=True, long=True) or []
        roots = [root for root in roots if any(p == root or p.startswith(root + "|") for p in selected)]
    if len(roots) != 1:
        raise ValueError("Open Mare_Rig.ma, or select one Mare rig when the scene contains several.")
    root = roots[0]
    if cmds.getAttr(root + ".mareRigVersion") not in ("1", "2"):
        raise ValueError("Unsupported Mare rig version.")
    return root


def _rig_bones(root=None):
    root = root or _rig_root()
    # Keep actor placement and scene layout out of the exported clip.
    nodes = cmds.listRelatives(root, allDescendents=True, type="joint", fullPath=True) or []
    return {cmds.getAttr(n + ".bbBone"): (n, cmds.getAttr(n + ".bbRest")[0])
            for n in nodes if cmds.attributeQuery("bbBone", node=n, exists=True)}


def _vector(values):
    if not all(math.isfinite(v) for v in values):
        raise ValueError("The sampled pose contains a non-finite transform.")
    return [round(v, 6) or 0 for v in values]


def _samples(root, first, last, seconds, fps):
    duration = (last - first) * seconds
    if fps is None:
        frames = {round((i - first) * seconds, 8): i for i in range(first, last + 1)}
    else:
        if not math.isfinite(fps) or fps <= 0:
            raise ValueError("Use a positive sample rate or None for the scene rate.")
        frames = {round(i / fps, 8): first + i / (fps * seconds)
                  for i in range(math.ceil(duration * fps))}
        frames[round(duration, 8)] = last

    # Keep authored switches even when they fall between samples.
    for attribute in ("wingPose", "facePose"):
        for ctrl in cmds.ls("*." + attribute, objectsOnly=True, recursive=True, long=True) or []:
            if not ctrl.startswith(root + "|"):
                continue
            for key in cmds.keyframe(ctrl + "." + attribute, query=True, timeChange=True) or []:
                if first <= key <= last:
                    frames[round((key - first) * seconds, 8)] = key
    return sorted(frames.items())


def bake(path, name, first, last, loop=False, fps=40):
    """Sample the selected rig in seconds. Use fps=None for one sample per scene frame."""
    path = Path(path)
    name = name.strip()
    if not name or int(first) != first or int(last) != last or first > last:
        raise ValueError("Use a clip name and an ascending range of whole frames.")
    if path.exists():
        raise FileExistsError("Choose a new animation file: " + str(path))
    if cmds.currentUnit(query=True, linear=True) != "cm" or cmds.currentUnit(query=True, angle=True) != "deg":
        raise ValueError("The Mare rig uses centimeters and degrees.")
    root = _rig_root()
    bones = _rig_bones(root)
    if not bones:
        raise ValueError("No Blockbench bones found.")
    seconds = om.MTime(1, om.MTime.uiUnit()).asUnits(om.MTime.kSeconds)
    samples = _samples(root, int(first), int(last), seconds, fps)
    orders = {bone: cmds.getAttr(node + ".rotateOrder") for bone, (node, _) in bones.items()}
    tracks = {bone: {"position": {}, "rotation": {}, "scale": {}} for bone in bones}
    current = cmds.currentTime(query=True)
    has_face_switch = FACE_REST.keys() <= bones.keys()
    switched = WING_GROUPS.union(FACE_REST) if has_face_switch else WING_GROUPS
    previous_scales = {}
    previous_rotations = {}
    try:
        for elapsed, frame in samples:
            cmds.currentTime(frame, update=True)
            time = str(elapsed)
            for bone, (node, rest) in bones.items():
                pos = cmds.getAttr(node + ".translate")[0]
                angles = cmds.getAttr(node + ".rotate")[0]
                rotation = om.MEulerRotation(*map(math.radians, angles), orders[bone])
                rotation = rotation.reorder(om.MEulerRotation.kXYZ)
                if bone in previous_rotations:
                    rotation = rotation.closestSolution(previous_rotations[bone])
                previous_rotations[bone] = rotation
                rx, ry, rz = map(math.degrees, rotation)
                tracks[bone]["position"][time] = _vector([rest[0]-pos[0], pos[1]-rest[1], pos[2]-rest[2]])
                tracks[bone]["rotation"][time] = _vector([-rx, -ry, rz])
                scale = _vector(cmds.getAttr(node + ".scale")[0])
                entry = scale
                if bone in switched:
                    previous = previous_scales.get(bone)
                    if previous is not None and previous != scale:
                        entry = {"pre": previous, "post": scale}
                    previous_scales[bone] = scale
                tracks[bone]["scale"][time] = entry
    finally:
        cmds.currentTime(current, update=True)
    # A body-only clip should leave the expression controller free.
    if has_face_switch and all(all(v == rest for v in tracks[b]["scale"].values())
                               for b, rest in FACE_REST.items()):
        for bone in FACE_REST:
            del tracks[bone]["scale"]
    result = {}
    for bone, channels in tracks.items():
        for channel, keys in channels.items():
            values = list(keys.values())
            neutral = [1, 1, 1] if channel == "scale" else [0, 0, 0]
            if all(value == neutral for value in values) and not (channel == "scale" and bone in switched):
                continue
            result.setdefault(bone, {})[channel] = values[0] if all(v == values[0] for v in values) else keys
    clip = {"animation_length": round((last-first)*seconds, 8), "loop": bool(loop), "bones": result}
    data = {"format_version": "1.8.0", "animations": {name: clip}}
    # Stage the finished JSON beside the destination. Windows rename rejects a concurrent overwrite.
    with tempfile.NamedTemporaryFile(mode="w", encoding="utf-8", dir=path.parent,
                                     prefix=".mare-", suffix=".tmp", delete=False) as handle:
        temp_path = Path(handle.name)
    try:
        temp_path.write_text(json.dumps(data, ensure_ascii=False, indent=2, allow_nan=False)+"\n", encoding="utf-8")
        if os.name == "nt":
            os.rename(temp_path, path)
        else:
            os.link(temp_path, path)
    finally:
        if temp_path.exists():
            temp_path.unlink()
    return str(path)


def show():
    window = "mareBlockbenchBake"
    if cmds.window(window, exists=True):
        cmds.deleteUI(window)
    cmds.window(window, title="Mare | Bake to Blockbench", sizeable=False)
    cmds.columnLayout(adjustableColumn=True, rowSpacing=6)
    label = cmds.textFieldGrp(label="Animation name", text="animation.mare.clip")
    frames = cmds.intFieldGrp(numberOfFields=2, label="First / last frame",
                              value1=int(cmds.playbackOptions(q=True, min=True)),
                              value2=int(cmds.playbackOptions(q=True, max=True)))
    rate = cmds.optionMenuGrp(label="Sample rate")
    for item in ("40 fps", "80 fps", "Scene rate"):
        cmds.menuItem(label=item)
    loop = cmds.checkBox(label="Loop")

    def export(*_):
        target = cmds.fileDialog2(fileMode=0, dialogStyle=2, caption="Save a new animation",
                                  fileFilter="Bedrock animation (*.json)")
        if not target:
            return
        try:
            output = bake(target[0], cmds.textFieldGrp(label, q=True, text=True),
                          cmds.intFieldGrp(frames, q=True, value1=True), cmds.intFieldGrp(frames, q=True, value2=True),
                          cmds.checkBox(loop, q=True, value=True),
                          fps=(40, 80, None)[cmds.optionMenuGrp(rate, q=True, select=True) - 1])
        except (ValueError, OSError, RuntimeError) as error:
            cmds.confirmDialog(title="Mare", message=str(error), button=["OK"])
            return
        cmds.inViewMessage(amg="Saved " + Path(output).name, pos="midCenter", fade=True)

    cmds.button(label="Bake animation...", command=export)
    cmds.showWindow(window)


if __name__ == "__main__":
    show()
