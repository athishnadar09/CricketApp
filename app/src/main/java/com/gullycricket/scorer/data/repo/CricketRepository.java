package com.gullycricket.scorer.data.repo;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.gullycricket.scorer.data.dao.BallEventDao;
import com.gullycricket.scorer.data.dao.InningsDao;
import com.gullycricket.scorer.data.dao.MatchDao;
import com.gullycricket.scorer.data.dao.PlayerDao;
import com.gullycricket.scorer.data.db.CricketDatabase;
import com.gullycricket.scorer.data.entity.BallEventEntity;
import com.gullycricket.scorer.data.entity.InningsEntity;
import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.entity.MatchPlayerEntity;
import com.gullycricket.scorer.data.entity.PlayerEntity;
import com.gullycricket.scorer.data.model.MatchPlayerWithDetails;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CricketRepository {
    private static volatile CricketRepository INSTANCE;

    private final PlayerDao playerDao;
    private final MatchDao matchDao;
    private final InningsDao inningsDao;
    private final BallEventDao ballEventDao;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    private CricketRepository(Context context) {
        CricketDatabase db = CricketDatabase.getInstance(context);
        this.playerDao = db.playerDao();
        this.matchDao = db.matchDao();
        this.inningsDao = db.inningsDao();
        this.ballEventDao = db.ballEventDao();
    }

    public static CricketRepository getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (CricketRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new CricketRepository(context);
                }
            }
        }
        return INSTANCE;
    }

    public ExecutorService getIoExecutor() {
        return ioExecutor;
    }

    public PlayerDao getPlayerDao() {
        return playerDao;
    }

    public MatchDao getMatchDao() {
        return matchDao;
    }

    public InningsDao getInningsDao() {
        return inningsDao;
    }

    public BallEventDao getBallEventDao() {
        return ballEventDao;
    }

    public LiveData<List<MatchEntity>> getAllMatchesLive() {
        return matchDao.getAllMatchesLive();
    }

    public LiveData<List<PlayerEntity>> getAllPlayersLive() {
        return playerDao.getAllPlayersLive();
    }

    public LiveData<List<PlayerEntity>> getActivePlayersLive() {
        return playerDao.getActivePlayersLive();
    }

    public void setPlayerArchived(long playerId, boolean archived, Runnable onDone) {
        ioExecutor.execute(() -> {
            playerDao.setArchived(playerId, archived);
            if (onDone != null) onDone.run();
        });
    }

    public LiveData<MatchEntity> getMatchLive(long matchId) {
        return matchDao.getMatchByIdLive(matchId);
    }

    public LiveData<List<MatchPlayerWithDetails>> getMatchPlayersLive(long matchId) {
        return matchDao.getMatchPlayersLive(matchId);
    }

    public LiveData<List<InningsEntity>> getInningsForMatchLive(long matchId) {
        return inningsDao.getInningsForMatchLive(matchId);
    }

    public LiveData<List<BallEventEntity>> getEventsForInningsLive(long inningsId) {
        return ballEventDao.getEventsForInningsLive(inningsId);
    }

    public void appendEvent(BallEventEntity event, Runnable onDone) {
        ioExecutor.execute(() -> {
            int maxSeq = ballEventDao.getMaxSequenceNumberSync(event.inningsId);
            event.sequenceNumber = maxSeq + 1;
            if (event.timestamp == 0L) {
                event.timestamp = System.currentTimeMillis();
            }
            ballEventDao.insert(event);
            if (onDone != null) onDone.run();
        });
    }

    public void undoLastEvent(long inningsId, Runnable onDone) {
        ioExecutor.execute(() -> {
            BallEventEntity last = ballEventDao.getLastEventForInningsSync(inningsId);
            if (last != null) {
                ballEventDao.delete(last);
            }
            if (onDone != null) onDone.run();
        });
    }

    public void updateEvent(BallEventEntity event, Runnable onDone) {
        ioExecutor.execute(() -> {
            ballEventDao.update(event);
            if (onDone != null) onDone.run();
        });
    }

    public void deleteEvent(BallEventEntity event, Runnable onDone) {
        ioExecutor.execute(() -> {
            ballEventDao.delete(event);
            if (onDone != null) onDone.run();
        });
    }

    public long getOrCreatePlayerSync(String name) {
        String trimmed = name.trim();
        PlayerEntity existing = playerDao.findByNameSync(trimmed);
        if (existing != null) {
            return existing.id;
        }
        return playerDao.insert(new PlayerEntity(trimmed, System.currentTimeMillis()));
    }

    public void addPlayerToMatchMidMatch(long matchId, String name, String teamSide, Runnable onDone) {
        ioExecutor.execute(() -> {
            long playerId = getOrCreatePlayerSync(name);
            List<MatchPlayerWithDetails> existing = matchDao.getMatchPlayersSync(matchId);
            boolean alreadyInMatch = false;
            for (MatchPlayerWithDetails mp : existing) {
                if (mp.playerId == playerId) {
                    alreadyInMatch = true;
                    break;
                }
            }
            if (!alreadyInMatch) {
                int count = existing.size() + 1;
                matchDao.insertMatchPlayer(new MatchPlayerEntity(matchId, playerId, teamSide, count, count));
            }
            if (onDone != null) onDone.run();
        });
    }
}
