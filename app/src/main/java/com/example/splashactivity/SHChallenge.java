package com.example.splashactivity;

public class SHChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"しゃ", "しゅ", "しょ"};
    }

    @Override
    protected String getCategoryName() {
        return "SH";
    }

    @Override
    protected int getBackgroundResource() {
        return R.drawable.yoon_castle;
    }

    @Override
    protected int getMonsterDrawable() {
        return R.drawable.golem;
    }

    @Override
    protected void playCharacterSound(String character) {
        switch (character) {
            case "しゃ": playSound(R.raw.sha_hira); break;
            case "しゅ": playSound(R.raw.shu_hira); break;
            case "しょ": playSound(R.raw.sho_hira); break;
        }
    }
}
