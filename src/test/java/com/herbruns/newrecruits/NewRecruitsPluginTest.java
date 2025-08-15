package com.herbruns.newrecruits;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class NewRecruitsPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(NewRecruitsPlugin.class);
		RuneLite.main(args);
	}
}