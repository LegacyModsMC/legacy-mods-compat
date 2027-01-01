package legacybridge.v1122.net.minecraft.item;

import legacybridge.v1122.net.minecraft.util.SoundEvent;

/** 1.12.2's music disc: its name and sound event; the bridge gives it a 26.3 jukebox song (LegacyRecords). */
public class ItemRecord extends Item {
    private String recordName;
    private SoundEvent sound;
    protected ItemRecord(String name, SoundEvent sound) {
        this.recordName = name;
        this.sound = sound;
        func_77625_d(1);
    }
    protected ItemRecord() {}
    /** getRecordNameLocal */
    public String func_150927_i() { return legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74838_a("item.record." + recordName + ".desc"); }
    public String legacyBridgeRecordName() { return recordName; }
    public SoundEvent legacyBridgeSound() { return sound; }
}
