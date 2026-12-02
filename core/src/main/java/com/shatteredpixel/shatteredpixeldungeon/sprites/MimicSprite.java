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

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.watabou.noosa.TextureFilm;

public class MimicSprite extends MobSprite {

	protected Animation advancedHiding;

	protected Animation hiding;

	{
		//adjust shadow slightly to account for 1 empty bottom pixel (used for border while hiding)
		perspectiveRaise    = 5 / 16f; //5 pixels
		shadowWidth         = 1f;
		shadowOffset        = -0.4f;
	}

	protected int texOffset(){
		return 0;
	}

	public MimicSprite() {
		super();

		int c = texOffset();

		texture( Assets.Sprites.MIMIC );

		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		advancedHiding = new Animation( 1, true );
		advancedHiding.frames( frames, 0+c);

		hiding = new Animation( 1, true );
		hiding.frames( frames, 1+c, 1+c, 1+c, 1+c, 1+c, 2+c);

		idle = new Animation( 5, true );
		idle.frames( frames, 3+c, 3+c, 3+c, 4+c, 4+c );

		run = new Animation( 10, true );
		run.frames( frames, 3+c, 4+c, 5+c, 6+c, 6+c, 5+c, 4+c );

		attack = new Animation( 10, false );
		attack.frames( frames, 3+c, 7+c, 8+c, 9+c );

		die = new Animation( 5, false );
		die.frames( frames, 10+c, 11+c, 12+c );

		play( idle );
	}
	
	@Override
	public void linkVisuals(Char ch) {
		super.linkVisuals(ch);
		if (ch.alignment == Char.Alignment.NEUTRAL) {
			hideMimic(ch);
		}
	}

	public void hideMimic(Char ch){
		if (ch instanceof Mimic && ((Mimic) ch).stealthy()){
			play(advancedHiding);
			visibleOutOfFFOV = true;
		} else {
			play(hiding);
			visibleOutOfFFOV = false;
		}
		hideSleep();
	}

	@Override
	public void play(Animation anim) {
		super.play(anim);
		if (anim != advancedHiding){
			visibleOutOfFFOV = false;
		}
	}

	@Override
	public void showSleep() {
		if (curAnim == hiding || curAnim == advancedHiding){
			return;
		}
		super.showSleep();
	}

	public static class Golden extends MimicSprite{
		@Override
		protected int texOffset() {
			return 16;
		}
	}

	public static class Crystal extends MimicSprite{
		@Override
		protected int texOffset() {
			return 32;
		}
	}

	public static class Ebony extends MimicSprite{
        private com.watabou.noosa.ColorBlock[] mouth;
        @Override public void draw(){
            super.draw();
            com.shatteredpixel.shatteredpixeldungeon.levels.Level level=com.shatteredpixel.shatteredpixeldungeon.Dungeon.level;
            if(!com.shatteredpixel.shatteredpixeldungeon.SPDSettings.extendedInterface()||ch==null||curAnim!=advancedHiding||level==null
                ||ch.pos<0||ch.pos>=level.length()||!level.heroFOV[ch.pos]
                ||level.map[ch.pos]!=com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR)return;
            if(mouth==null){
                mouth=new com.watabou.noosa.ColorBlock[]{
                    new com.watabou.noosa.ColorBlock(8,4,0xFF35131B),
                    new com.watabou.noosa.ColorBlock(6,1,0xFF9B424B),
                    new com.watabou.noosa.ColorBlock(1,2,0xFFE9D9B3),
                    new com.watabou.noosa.ColorBlock(1,2,0xFFE9D9B3),
                    new com.watabou.noosa.ColorBlock(1,2,0xFFE9D9B3),
                    new com.watabou.noosa.ColorBlock(1,1,0xFFE9D9B3)
                };
            }
            int[] dx={0,1,1,4,6,3},dy={0,2,0,0,0,3};
            for(int i=0;i<mouth.length;i++){
                mouth[i].camera=camera();
                mouth[i].x=x+4+dx[i];mouth[i].y=y+9+dy[i];mouth[i].draw();
            }
        }
        @Override public void destroy(){
            if(mouth!=null)for(com.watabou.noosa.ColorBlock b:mouth)b.destroy();
            super.destroy();
        }
		@Override
		protected int texOffset() {
			return 48;
		}

		@Override
		public void hideMimic(Char ch) {
			super.hideMimic(ch);
			alpha(0.2f);
		}

		@Override
		public void resetColor() {
			super.resetColor();
			if (advancedHiding != null && curAnim == advancedHiding){
				alpha(0.2f);
			}
		}

		@Override
		public void play(Animation anim) {
			if (curAnim == advancedHiding && anim != advancedHiding){
				alpha(1f);
			}
			super.play(anim);
		}
	}

}
