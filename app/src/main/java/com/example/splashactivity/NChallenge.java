package com.example.splashactivity;

public class NChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"な", "に", "ぬ", "ね", "の"};
    }

    @Override
    protected String getCategoryName() {
        return "N";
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
            case "な": playSound(R.raw.na_hira); break;
            case "に": playSound(R.raw.ni_hira); break;
            case "ぬ": playSound(R.raw.nu_hira); break;
            case "ね": playSound(R.raw.ne_hira); break;
            case "の": playSound(R.raw.no_hira); break;
        }
    }
}
