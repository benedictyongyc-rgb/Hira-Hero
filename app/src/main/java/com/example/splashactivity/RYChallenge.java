package com.example.splashactivity;

public class RYChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"りゃ", "りゅ", "りょ"};
    }

    @Override
    protected String getCategoryName() {
        return "RY";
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
            case "りゃ": playSound(R.raw.rya_hira); break;
            case "りゅ": playSound(R.raw.ryu_hira); break;
            case "りょ": playSound(R.raw.ryo_hira); break;
        }
    }
}
