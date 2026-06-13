package com.example.splashactivity;

public class WNChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"わ", "を", "ん"};
    }

    @Override
    protected String getCategoryName() {
        return "WN";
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
            case "わ": playSound(R.raw.wa_hira); break;
            case "を": playSound(R.raw.wo_hira); break;
            case "ん": playSound(R.raw.n_hira); break;
        }
    }
}
