package dev.logging4j.currymod.util;

import com.google.common.collect.Sets;
import lombok.experimental.UtilityClass;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;

import java.util.Set;

@UtilityClass
public class ResourceBank {

    public final Identifier NAZI_CLOUDS = of("textures/enviorment/nazi_clouds.png");

    public final Identifier AVERI = of("textures/imhere.png");
    public final Identifier SHARTY = of("textures/sharty.png");


    public final Identifier SPECIAL_SOY_GROUP_CAPE = of("textures/cape/soycape.png");
    public final Identifier FRECKY_THE_NIGGER = of("textures/cape/freckythenigger.png");
    public final Identifier LONG_NOSE = of("textures/cape/longnose.png");
    public final Identifier PROF_FLOYDE = of("textures/cape/proffloyde.png");
    public final Identifier NICKEL_PINCHER = of("textures/cape/nickelpincher.png");
    public final Identifier LARPGOD_CC = of("textures/cape/larpgodcape.png");

    public final Identifier JEW_SKIN = of("textures/skins/jew.png");

    public final Identifier BASKETBALL_PERSON = of("textures/entity/enderman/enderman.png");
    public final Identifier BASKETBALL_PERSON_EYES = of("textures/entity/enderman/enderman_eyes.png");

    public final Identifier TITLE = of("textures/gui/title.png");
    public final Identifier LOGO = of("icon.png");



    public Identifier of(String path) {
        return Identifier.of("currymod", path);
    }
}
