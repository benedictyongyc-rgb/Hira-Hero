package com.example.splashactivity;

public class MYChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"みゃ", "みゅ", "みょ"};
    }

    @Override
    protected String getCategoryName() {
        return "MY";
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
            case "みゃ": playSound(R.raw.mya_hira); break;
            case "みゅ": playSound(R.raw.myu_hira); break;
            case "みょ": playSound(R.raw.myo_hira); break;
        }
    }
}
