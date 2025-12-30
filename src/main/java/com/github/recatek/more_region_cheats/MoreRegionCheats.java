package com.github.recatek.more_region_cheats;

import init.sprite.UI.UI;
import settlement.room.industry.module.IndustryRegion;
import snake2d.LOG;
import snake2d.util.gui.GuiSection;
import snake2d.util.gui.renderable.RENDEROBJ;
import util.data.INT;
import util.data.INT_O;
import util.gui.misc.GButt;
import util.gui.misc.GText;
import util.gui.slider.GSliderInt;
import world.map.regions.Region;
import world.map.regions.RegionInfo;
import world.region.RD;
import world.region.RDProspects;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.util.Optional;

import snake2d.util.sets.ArrayList;

public class MoreRegionCheats {
    public interface Padd {
        void execute(RENDEROBJ obj);
    }

    public interface GetReg {
        Region execute();
    }

    public static void addButtons(GetReg getReg, Padd padd) {
        try {
            Field allField = RDProspects.class.getDeclaredField("all");
            allField.setAccessible(true);

            ArrayList<?> all = (ArrayList<?>) allField.get(RD.PROSPECT());
            Class<?> iiClass = Class.forName("world.region.RDProspects$II");
            Field dataField = iiClass.getDeclaredField("data");
            dataField.setAccessible(true);

            Field moistureField = RegionInfo.class.getDeclaredField("fertility");
            Field areaField = RegionInfo.class.getDeclaredField("area");
            Field climateTerrMinField = RegionInfo.class.getDeclaredField("climateTerrMin");

            moistureField.setAccessible(true);
            areaField.setAccessible(true);
            climateTerrMinField.setAccessible(true);

            {
                GuiSection s = new GuiSection();
                s.add(new GText(UI.FONT().S, "area"), 0, 0);
                INT.INTE ii = new INT.INTE() {

                    @Override
                    public int min() {
                        return 1;
                    }

                    @Override
                    public int max() { return 512; }

                    @Override
                    public int get() { return (int) tryGet(areaField, getReg.execute().info).orElse(0); }

                    @Override
                    public void set(int t) { trySet(areaField, getReg.execute().info, t); }
                };

                s.addRightC(8, new GSliderInt(ii, 100, true));
                padd.execute(s);
            }

            {
                GuiSection s = new GuiSection();
                s.add(new GText(UI.FONT().S, "moisture"), 0, 0);
                INT.INTE ii = new INT.INTE() {

                    @Override
                    public int min() { return 1; }

                    @Override
                    public int max() { return 255; }

                    @Override
                    public int get() {
                        return Byte.toUnsignedInt((byte)tryGet(moistureField, getReg.execute().info).orElse((byte)0));
                    }

                    @Override
                    public void set(int t) { trySet(moistureField, getReg.execute().info, (byte)t); }
                };

                s.addRightC(8, new GSliderInt(ii, 100, true));
                padd.execute(s);
            }

            {
                GuiSection s = new GuiSection();
                s.add(new GText(UI.FONT().S, "climate"), 0, 0);
                INT.INTE ii = new INT.INTE() {

                    @Override
                    public int min() {
                        return 0;
                    }

                    @Override
                    public int max() { return 255; }

                    @Override
                    public int get() {
                        byte[] climateTerrMin =
                            (byte[]) tryGet(climateTerrMinField, getReg.execute().info).orElse(new byte[] { 0 });
                        return Byte.toUnsignedInt(climateTerrMin[0]);
                    }

                    @Override
                    public void set(int t) {
                        Optional<byte[]> get = tryGet(climateTerrMinField, getReg.execute().info);
                        get.ifPresent(values -> {
                            values[0] = (byte)t;
                            trySet(climateTerrMinField, getReg.execute().info, values);
                        });
                    }
                };

                s.addRightC(8, new GSliderInt(ii, 100, true));
                padd.execute(s);
            }

            for (IndustryRegion ir : IndustryRegion.ALL()) {
                padd.execute(new GButt.ButtPanel(ir.ins.blue.key) {

                    @Override
                    protected void clickA() {
                        Optional<INT_O.INT_OE<Region>> get = tryGet(dataField, all.get(ir.index));
                        get.ifPresent(value -> {
                            value.set(getReg.execute(), (value.get(getReg.execute()) + 1) & 0b11);
                        });
                    }
                });
            }
        } catch (Exception e) {
            LOG.err(stringify(e));
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> Optional<T> tryGet(Field field, Object o) {
        try {
            return Optional.of((T)field.get(o));
        } catch (Exception e) {
            LOG.err(stringify(e));
            return Optional.empty();
        }
    }

    private static <T> void trySet(Field field, Object o, T value) {
        try {
            field.set(o, value);
        } catch (Exception e) {
            LOG.err(stringify(e));
        }
    }

    private static String stringify(Throwable throwable) {
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        throwable.printStackTrace(printWriter);

        return stringWriter.toString();
    }
}

