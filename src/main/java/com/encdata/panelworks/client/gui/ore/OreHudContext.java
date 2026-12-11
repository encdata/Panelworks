package com.encdata.panelworks.client.gui.ore;

public record OreHudContext(boolean worldAvailable, boolean screenOpen, boolean hideGui,
                            boolean spectator, boolean windowActive, boolean overlayOpen,
                            OreHudScreen screen) {}
