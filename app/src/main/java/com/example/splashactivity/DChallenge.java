package com.example.splashactivity;

public class DChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"だ", "ぢ", "づ", "で", "ど"};
    }

    @Override
    protected String getCategoryName() {
        return "D";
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
            case "だ": playSound(R.raw.da_hira); break;
            case "ぢ": playSound(R.raw.di_hira); break;
            case "づ": playSound(R.raw.du_hira); break;
            case "で": playSound(R.raw.de_hira); break;
            case "ど": playSound(R.raw.do_hira); break;
        }
    }
}
