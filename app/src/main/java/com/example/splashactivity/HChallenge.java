package com.example.splashactivity;

public class HChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"は", "ひ", "ふ", "へ", "ほ"};
    }

    @Override
    protected String getCategoryName() {
        return "H";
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
            case "は": playSound(R.raw.ha_hira); break;
            case "ひ": playSound(R.raw.hi_hira); break;
            case "ふ": playSound(R.raw.fu_hira); break;
            case "へ": playSound(R.raw.he_hira); break;
            case "ほ": playSound(R.raw.ho_hira); break;
        }
    }
}
