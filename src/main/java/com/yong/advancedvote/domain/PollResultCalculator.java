package com.yong.advancedvote.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 투표 결과를 계산한다 (SPEC 4장).
 * 저장소나 웹 계층에 의존하지 않는 순수 로직이며, 결과는 저장하지 않고 조회할 때마다 계산한다.
 */
public final class PollResultCalculator {

    /** 순위 규칙 1~3: 불가 수 오름차순 → 좋아요 수 내림차순 → 등록 순서 오름차순. */
    private static final Comparator<OptionTally> RANKING = Comparator
            .comparingInt(OptionTally::vetoCount)
            .thenComparing(Comparator.comparingInt(OptionTally::greatCount).reversed())
            .thenComparingInt(tally -> tally.option().order());

    private PollResultCalculator() {
    }

    public static PollResult calculate(List<PollOption> options, List<Participant> participants) {
        if (participants.isEmpty()) {
            return new PollResult(PollResult.Status.NO_RESPONSES, 0, List.of());
        }

        List<OptionTally> ranking = options.stream()
                .map(option -> tally(option, participants))
                .sorted(RANKING)
                .toList();

        PollResult.Status status = ranking.getFirst().vetoCount() == 0
                ? PollResult.Status.ALL_AVAILABLE
                : PollResult.Status.NO_OPTION_FOR_ALL;
        return new PollResult(status, participants.size(), ranking);
    }

    private static OptionTally tally(PollOption option, List<Participant> participants) {
        int greatCount = 0;
        List<String> ifNeeded = new ArrayList<>();
        List<Veto> vetoes = new ArrayList<>();

        for (Participant participant : participants) {
            Answer answer = participant.answerFor(option.id()).orElse(null);
            if (answer == null || answer.isVeto()) {
                String memo = answer == null ? null : answer.memo();
                vetoes.add(new Veto(participant.name(), memo));
            } else if (answer.level() == Level.GREAT) {
                greatCount++;
            } else {
                ifNeeded.add(participant.name());
            }
        }

        return new OptionTally(option, greatCount, ifNeeded, vetoes);
    }
}
