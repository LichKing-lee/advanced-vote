package com.yong.advancedvote.domain;

import java.util.List;

public record OptionTally(
        PollOption option,
        int greatCount,
        List<String> ifNeeded,
        List<Veto> vetoes) {

    public OptionTally {
        ifNeeded = List.copyOf(ifNeeded);
        vetoes = List.copyOf(vetoes);
    }

    public int vetoCount() {
        return vetoes.size();
    }
}
