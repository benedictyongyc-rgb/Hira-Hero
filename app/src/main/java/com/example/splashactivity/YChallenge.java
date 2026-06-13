package com.example.splashactivity;

public class YChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"や", "ゆ", "よ"};
    }

    @Override
    protected String getCategoryName() {
        return "Y";
    }

    @Override
    protected int getBackgroundResource() {
        return R.drawable.seion_castle;
    }

    @Override
    protected int getMonsterDrawable() {
        return R.drawable.goblin;
    }

    @Override
    protected void playCharacterSound(String character) {
        switch (character) {
            case "や": playSound(R.raw.ya_hira); break;
            case "ゆ": playSound(R.raw.yu_hira); break;
            case "よ": playSound(R.raw.yo_hira); break;
        }
    }
}
