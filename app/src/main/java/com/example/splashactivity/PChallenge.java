package com.example.splashactivity;

public class PChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"ぱ", "ぴ", "ぷ", "ぺ", "ぽ"};
    }

    @Override
    protected String getCategoryName() {
        return "P";
    }

    @Override
    protected int getBackgroundResource() {
        return R.drawable.handakuon_castle;
    }

    @Override
    protected int getMonsterDrawable() {
        return R.drawable.red_dragon;
    }

    @Override
    protected void playCharacterSound(String character) {
        switch (character) {
            case "ぱ": playSound(R.raw.pa_hira); break;
            case "ぴ": playSound(R.raw.pi_hira); break;
            case "ぷ": playSound(R.raw.pu_hira); break;
            case "ぺ": playSound(R.raw.pe_hira); break;
            case "ぽ": playSound(R.raw.po_hira); break;
        }
    }
}
