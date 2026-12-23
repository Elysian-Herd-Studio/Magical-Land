package top.elysianherd.magicaland.client.config.style;

/** 各部位独立编号，界面按所属部位显示款式序号。 */
public enum PonyStylePart {
    FRONT_MANE("FrontMane", "text.magicaland.style.generic.mane"),
    BACK_MANE("BackMane", "text.magicaland.style.generic.mane"),
    TAIL("Tail", "text.magicaland.style.generic.tail"),
    EYE("CommonFace", "text.magicaland.style.generic.eye");

    public final String boneSuffix;
    public final String genericNameLangKey;

    PonyStylePart(String boneSuffix, String genericNameLangKey) {
        this.boneSuffix = boneSuffix;
        this.genericNameLangKey = genericNameLangKey;
    }
}
