package com.example.splashactivity;

public class BChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"ば", "び", "ぶ", "べ", "ぼ"};
    }

    @Override
    protected String getCategoryName() {
        return "B";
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
            case "ば": playSound(R.raw.ba_hira); break;
            case "び": playSound(R.raw.bi_hira); break;
            case "ぶ": playSound(R.raw.bu_hira); break;
            case "べ": playSound(R.raw.be_hira); break;
            case "ぼ": playSound(R.raw.bo_hira); break;
        }
    }
}
