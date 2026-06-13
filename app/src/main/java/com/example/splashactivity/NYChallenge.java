package com.example.splashactivity;

public class NYChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"にゃ", "にゅ", "にょ"};
    }

    @Override
    protected String getCategoryName() {
        return "NY";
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
            case "にゃ": playSound(R.raw.nya_hira); break;
            case "にゅ": playSound(R.raw.nyu_hira); break;
            case "にょ": playSound(R.raw.nyo_hira); break;
        }
    }
}
