package com.yong.advancedvote.domain;

import java.util.List;

/**
 * 한 후보의 집계 값 (SPEC 4장).
 * {@code ifNeeded}는 "조정하면 가능"을 고른 참여자 이름, {@code vetoes}는 불가인 참여자와 메모이며, 둘 다 참여자 순서대로다.
 */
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
