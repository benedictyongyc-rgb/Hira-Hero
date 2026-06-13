package com.example.splashactivity;

public class TChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"た", "ち", "つ", "て", "と"};
    }

    @Override
    protected String getCategoryName() {
        return "T";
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
            case "た": playSound(R.raw.ta_hira); break;
            case "ち": playSound(R.raw.chi_hira); break;
            case "つ": playSound(R.raw.tsu_hira); break;
            case "て": playSound(R.raw.te_hira); break;
            case "と": playSound(R.raw.to_hira); break;
        }
    }
}
