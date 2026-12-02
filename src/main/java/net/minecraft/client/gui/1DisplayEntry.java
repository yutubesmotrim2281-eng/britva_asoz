package net.minecraft.client.gui;

import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
record Gui$1DisplayEntry(Component name, Component score, int scoreWidth) {
}
