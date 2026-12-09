/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class Challenges {

	//Some of these internal IDs are outdated and don't represent what these challenges do
	public static final int NO_FOOD				= 1;
	public static final int NO_ARMOR			= 2;
	public static final int NO_HEALING			= 4;
	public static final int NO_HERBALISM		= 8;
	public static final int SWARM_INTELLIGENCE	= 16;
	public static final int DARKNESS			= 32;
	public static final int NO_SCROLLS		    = 64;
	public static final int CHAMPION_ENEMIES	= 128;
	public static final int STRONGER_BOSSES 	= 256;
	public static final int OVERKILL_DOOM_MODE = 512;
	public static final int LEGACY_GODS_CHOSEN_ONE = 1024;
	public static final int ABSOLUTE_NIGHTMARE_MODE = 2048;
	// God's Chosen One is the ascent medal for Overkill, not a separate challenge.
	public static final int GODS_CHOSEN_ONE = OVERKILL_DOOM_MODE;

	public static final int MAX_VALUE           = 4095;
	public static final int MAX_CHALS           = 11;

	public static final String[] NAME_IDS = {
			"champion_enemies",
			"stronger_bosses",
			"no_food",
			"no_armor",
			"no_healing",
			"no_herbalism",
			"swarm_intelligence",
			"darkness",
			"no_scrolls",
		"overkill_doom_mode",
			"absolute_nightmare_mode"
	};

	public static final int[] MASKS = {
			CHAMPION_ENEMIES, STRONGER_BOSSES, NO_FOOD, NO_ARMOR, NO_HEALING, NO_HERBALISM, SWARM_INTELLIGENCE, DARKNESS, NO_SCROLLS, OVERKILL_DOOM_MODE, ABSOLUTE_NIGHTMARE_MODE
	};

	/** Absolute Nightmare inherits every Overkill Doom modifier. */
	public static boolean isOverkillMode(){
		return Dungeon.isChallenged(OVERKILL_DOOM_MODE) || Dungeon.isChallenged(ABSOLUTE_NIGHTMARE_MODE);
	}

	public static boolean isAbsoluteNightmareMode(){
		return Dungeon.isChallenged(ABSOLUTE_NIGHTMARE_MODE);
	}

	/** Additional Absolute Nightmare multiplier layered on top of Overkill by dungeon region. */
	public static float absoluteNightmareMultiplier(){
		int depth = Math.max(1, Math.min(25, Math.abs(Dungeon.depth)));
		if (depth <= 5) return 2f;
		if (depth <= 10) return 3f;
		if (depth <= 15) return 5f;
		if (depth <= 20) return 10f;
		return 20f;
	}

	/** Floor-based monster multiplier used by Overkill Doom and Absolute Nightmare. */
	public static float overkillMonsterMultiplier(){
		int depth = Math.max(1, Math.min(25, Math.abs(Dungeon.depth)));
		if (depth <= 5) return 5f;
		if (depth <= 10) return 10f;
		if (depth <= 15) return 20f;
		if (depth <= 20) return 35f;
		return 50f;
	}

	public static int activeChallenges(){
		return activeChallenges(Dungeon.challenges);
	}

	public static int activeChallenges(int mask){
		int chCount = 0;
		for (int ch : Challenges.MASKS){
			if ((mask & ch) != 0) chCount++;
		}
		return chCount;
	}

	public static boolean isItemBlocked( Item item ){

		if (Dungeon.isChallenged(NO_HERBALISM) && item instanceof Dewdrop){
			return true;
		}

		return false;

	}

}