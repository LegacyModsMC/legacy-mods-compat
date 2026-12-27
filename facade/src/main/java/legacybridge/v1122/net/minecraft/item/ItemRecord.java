package legacybridge.v1122.net.minecraft.item;

/** 1.12.2's music disc: its name and sound event; the bridge gives it a 26.3 jukebox song (LegacyRecords). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemRecord extends legacybridge.v1122.net.minecraft.item.Item {
    private String recordName;
    private legacybridge.v1122.net.minecraft.util.SoundEvent sound;
    protected ItemRecord(java.lang.String name, legacybridge.v1122.net.minecraft.util.SoundEvent sound) {
        this.recordName = name;
        this.sound = sound;
        func_77625_d(1);
    }
    protected ItemRecord() {}
    /** getRecordNameLocal */
    public java.lang.String func_150927_i() { return legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74838_a("item.record." + recordName + ".desc"); }
    public String legacyBridgeRecordName() { return recordName; }
    public legacybridge.v1122.net.minecraft.util.SoundEvent legacyBridgeSound() { return sound; }
}
