package com.example.splashactivity;

public class GChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"が", "ぎ", "ぐ", "げ", "ご"};
    }

    @Override
    protected String getCategoryName() {
        return "G";
    }

    @Override
    protected int getBackgroundResource() {
        return R.drawable.dakuon_castle;
    }

    @Override
    protected int getMonsterDrawable() {
        return R.drawable.red_dragon;
    }

    @Override
    protected void playCharacterSound(String character) {
        switch (character) {
            case "が": playSound(R.raw.ga_hira); break;
            case "ぎ": playSound(R.raw.gi_hira); break;
            case "ぐ": playSound(R.raw.gu_hira); break;
            case "げ": playSound(R.raw.ge_hira); break;
            case "ご": playSound(R.raw.go_hira); break;
        }
    }
}
