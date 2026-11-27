package com.baqollak.repositories;

import com.baqollak.models.Poll;
import com.baqollak.models.PollOption;
import com.baqollak.models.PollVote;
import com.baqollak.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PollVoteRepository extends JpaRepository<PollVote, Long> {

    Optional<PollVote> findByUserAndPoll(User user, Poll poll);

    boolean existsByUserAndPoll(User user, Poll poll);

    long countByOption(PollOption option);

    long countByPoll(Poll poll);
}
