package com.example.splashactivity;

public class MChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"ま", "み", "む", "め", "も"};
    }

    @Override
    protected String getCategoryName() {
        return "M";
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
            case "ま": playSound(R.raw.ma_hira); break;
            case "み": playSound(R.raw.mi_hira); break;
            case "む": playSound(R.raw.mu_hira); break;
            case "め": playSound(R.raw.me_hira); break;
            case "も": playSound(R.raw.mo_hira); break;
        }
    }
}
