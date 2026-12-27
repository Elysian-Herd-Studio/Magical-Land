package top.elysianherd.magicaland.client.render;

import top.elysianherd.magicaland.client.render.PonyHeldItems.Grip;

/** 同时分配两手，保证嘴和前蹄各自只接一件物品。 */
record PonyGrips(Grip main, Grip off) {
    enum Pose {
        GROUND, WADE, BUSY, FLIGHT, EMOTE;

        boolean tracksMotion() { return canTransfer() || this == FLIGHT; }
        boolean canTransfer() { return this == GROUND || this == WADE; }
    }

    enum Kind { EMPTY, ITEM, FLAT, TOOL, BOW, SHIELD }

    enum Use {
        NONE, MAIN, OFF, EAT_MAIN, EAT_OFF, SCOPE_MAIN, FINISH_MAIN, FINISH_OFF;

        boolean offhand() { return this == OFF || this == EAT_OFF; }
    }

    static PonyGrips resolve(Pose pose, Kind main, Kind off, boolean wings, Use use,
                             Grip shield, boolean bracing, boolean recovering) {
        if (pose == Pose.FLIGHT) return flight(main, off, wings, use);
        if (pose == Pose.EMOTE) {
            return new PonyGrips(main == Kind.TOOL ? Grip.MOUTH : main == Kind.SHIELD ? Grip.SHIELD : Grip.NONE,
                    stored(off, wings, Grip.SHIELD, true));
        }

        boolean activeOff = use.offhand() && off != Kind.SHIELD && off != Kind.EMPTY;
        boolean feedingWing = wings && pose.canTransfer() && use == Use.EAT_OFF;
        Grip secondary = !activeOff || feedingWing ? stored(off, wings, shield, false)
                : held(off, pose, use == Use.EAT_OFF, shield, false);

        Grip primary;
        if (main == Kind.SHIELD) primary = shield;
        else if (main == Kind.FLAT && wings && (pose.canTransfer() || use == Use.NONE || use.offhand()))
            primary = Grip.WING;
        else if (main == Kind.TOOL && secondary == Grip.BOW) primary = Grip.MOUTH;
        else if (main == Kind.TOOL && (feedingWing || recovering)) primary = Grip.WING;
        else if (activeOff || recovering) primary = Grip.NONE;
        else primary = held(main, pose, use == Use.EAT_MAIN, shield, bracing);
        return new PonyGrips(primary, secondary);
    }

    private static Grip held(Kind item, Pose pose, boolean eating, Grip shield, boolean bracing) {
        return switch (item) {
            case EMPTY -> Grip.NONE;
            case SHIELD -> shield;
            case TOOL -> Grip.MOUTH;
            case BOW -> pose.tracksMotion() && !bracing ? Grip.BOW : Grip.BITE;
            case ITEM, FLAT -> eating ? Grip.FOOD : bracing ? Grip.BITE : Grip.CARRY;
        };
    }

    private static Grip stored(Kind off, boolean wings, Grip shield, boolean wingsBusy) {
        if (off == Kind.EMPTY) return Grip.NONE;
        if (off == Kind.SHIELD) return shield;
        if (!wings) return Grip.SATCHEL;
        return wingsBusy ? Grip.NONE : Grip.WING;
    }

    private static PonyGrips flight(Kind main, Kind off, boolean wings, Use use) {
        if (use == Use.FINISH_MAIN)
            return new PonyGrips(Grip.AIR, stored(off, wings, Grip.SHIELD, true));
        if (use == Use.FINISH_OFF)
            return new PonyGrips(main == Kind.SHIELD ? Grip.SHIELD : Grip.NONE, Grip.AIR);
        if (off != Kind.EMPTY && off != Kind.SHIELD && (main == Kind.EMPTY || use.offhand())) {
            Grip primary = main == Kind.SHIELD ? Grip.SHIELD : Grip.NONE;
            if (off == Kind.TOOL && !use.offhand())
                return new PonyGrips(primary, wings ? Grip.AIR : Grip.SATCHEL);
            return new PonyGrips(primary, airborne(off));
        }
        Grip secondary = stored(off, wings, Grip.SHIELD, true);
        if (!wings && off != Kind.EMPTY && use != Use.SCOPE_MAIN)
            return new PonyGrips(held(main, Pose.FLIGHT, use == Use.EAT_MAIN, Grip.SHIELD, false), secondary);
        return new PonyGrips(airborne(main), secondary);
    }

    private static Grip airborne(Kind kind) {
        return switch (kind) {
            case EMPTY -> Grip.NONE;
            case SHIELD -> Grip.SHIELD;
            case TOOL -> Grip.MOUTH;
            case BOW -> Grip.BOW;
            case ITEM, FLAT -> Grip.AIR;
        };
    }
}
