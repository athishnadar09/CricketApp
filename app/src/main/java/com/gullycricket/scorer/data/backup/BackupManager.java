package com.gullycricket.scorer.data.backup;

import android.content.Context;

import com.gullycricket.scorer.data.db.CricketDatabase;
import com.gullycricket.scorer.data.entity.BallEventEntity;
import com.gullycricket.scorer.data.entity.InningsEntity;
import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.entity.MatchPlayerEntity;
import com.gullycricket.scorer.data.entity.PlayerEntity;
import com.gullycricket.scorer.data.model.HouseRules;
import com.gullycricket.scorer.data.model.MatchPlayerWithDetails;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BackupManager {

    public static class ImportResult {
        public int playersAdded;
        public int playersExisting;
        public int matchesAdded;
        public int matchesSkipped;

        public String toSummary() {
            return String.format(Locale.US,
                    "Imported %d new player(s) (%d already existed) and %d new match(es) (%d skipped as duplicates).",
                    playersAdded, playersExisting, matchesAdded, matchesSkipped);
        }
    }

    public static String exportToJson(Context context) throws Exception {
        CricketDatabase db = CricketDatabase.getInstance(context);
        JSONObject root = new JSONObject();
        root.put("formatVersion", 1);
        root.put("exportedAt", System.currentTimeMillis());

        // Players
        List<PlayerEntity> players = db.playerDao().getAllPlayersSync();
        JSONArray playersArr = new JSONArray();
        for (PlayerEntity p : players) {
            JSONObject o = new JSONObject();
            o.put("id", p.id);
            o.put("name", p.name);
            o.put("nickname", p.nickname != null ? p.nickname : "");
            o.put("photoPath", p.photoPath != null ? p.photoPath : "");
            o.put("battingStyle", p.battingStyle != null ? p.battingStyle : "");
            o.put("bowlingStyle", p.bowlingStyle != null ? p.bowlingStyle : "");
            o.put("isArchived", p.isArchived);
            o.put("createdAt", p.createdAt);
            playersArr.put(o);
        }
        root.put("players", playersArr);

        // Matches + nested matchPlayers + innings + ballEvents
        List<MatchEntity> matches = db.matchDao().getAllMatchesSync();
        JSONArray matchesArr = new JSONArray();
        for (MatchEntity m : matches) {
            JSONObject mo = new JSONObject();
            mo.put("id", m.id);
            mo.put("teamAName", m.teamAName);
            mo.put("teamBName", m.teamBName);
            mo.put("totalOvers", m.totalOvers);
            mo.put("ballsPerOver", m.ballsPerOver);
            mo.put("maxOversPerBowler", m.maxOversPerBowler);
            mo.put("tossWinnerTeam", m.tossWinnerTeam != null ? m.tossWinnerTeam : MatchEntity.TEAM_A);
            mo.put("tossDecision", m.tossDecision != null ? m.tossDecision : MatchEntity.DECISION_BAT);
            mo.put("tossCallerTeam", m.tossCallerTeam != null ? m.tossCallerTeam : "");
            mo.put("tossCall", m.tossCall != null ? m.tossCall : "");
            mo.put("tossCoinResult", m.tossCoinResult != null ? m.tossCoinResult : "");
            mo.put("status", m.status);
            mo.put("winnerSummary", m.winnerSummary != null ? m.winnerSummary : "");
            mo.put("manOfTheMatchOverridePlayerId", m.manOfTheMatchOverridePlayerId);
            mo.put("createdAt", m.createdAt);
            mo.put("completedAt", m.completedAt);

            HouseRules hr = m.houseRules != null ? m.houseRules : new HouseRules();
            JSONObject hro = new JSONObject();
            hro.put("strikeChangesOn1D", hr.strikeChangesOn1D);
            hro.put("wideRebowl", hr.wideRebowl);
            hro.put("wideRuns", hr.wideRuns);
            hro.put("noBallRebowl", hr.noBallRebowl);
            hro.put("noBallRuns", hr.noBallRuns);
            hro.put("freeHitEnabled", hr.freeHitEnabled);
            hro.put("lastManBatting", hr.lastManBatting);
            hro.put("sixIsOut", hr.sixIsOut);
            mo.put("houseRules", hro);

            List<MatchPlayerWithDetails> mps = db.matchDao().getMatchPlayersSync(m.id);
            JSONArray mpArr = new JSONArray();
            for (MatchPlayerWithDetails mp : mps) {
                JSONObject mpo = new JSONObject();
                mpo.put("playerId", mp.playerId);
                mpo.put("teamSide", mp.teamSide);
                mpo.put("battingOrderA", mp.battingOrderA);
                mpo.put("battingOrderB", mp.battingOrderB);
                mpArr.put(mpo);
            }
            mo.put("matchPlayers", mpArr);

            List<InningsEntity> inningsList = db.inningsDao().getInningsForMatchSync(m.id);
            JSONArray innArr = new JSONArray();
            for (InningsEntity inn : inningsList) {
                JSONObject io = new JSONObject();
                io.put("inningsNumber", inn.inningsNumber);
                io.put("battingTeam", inn.battingTeam);
                io.put("bowlingTeam", inn.bowlingTeam);
                io.put("openingStrikerId", inn.openingStrikerId);
                io.put("openingNonStrikerId", inn.openingNonStrikerId);
                io.put("openingBowlerId", inn.openingBowlerId);
                io.put("targetRuns", inn.targetRuns);
                io.put("isCompleted", inn.isCompleted);

                List<BallEventEntity> events = db.ballEventDao().getEventsForInningsSync(inn.id);
                JSONArray evArr = new JSONArray();
                for (BallEventEntity ev : events) {
                    JSONObject eo = new JSONObject();
                    eo.put("sequenceNumber", ev.sequenceNumber);
                    eo.put("eventType", ev.eventType);
                    eo.put("strikerId", ev.strikerId);
                    eo.put("nonStrikerId", ev.nonStrikerId);
                    eo.put("bowlerId", ev.bowlerId);
                    eo.put("runsScored", ev.runsScored);
                    eo.put("isDeclared", ev.isDeclared);
                    eo.put("extraType", ev.extraType);
                    eo.put("extraRuns", ev.extraRuns);
                    eo.put("isWicket", ev.isWicket);
                    eo.put("wicketType", ev.wicketType != null ? ev.wicketType : "");
                    eo.put("dismissedPlayerId", ev.dismissedPlayerId);
                    eo.put("fielderId", ev.fielderId);
                    eo.put("newPlayerId", ev.newPlayerId);
                    eo.put("timestamp", ev.timestamp);
                    evArr.put(eo);
                }
                io.put("events", evArr);
                innArr.put(io);
            }
            mo.put("innings", innArr);
            matchesArr.put(mo);
        }
        root.put("matches", matchesArr);
        return root.toString(2);
    }

    public static ImportResult importFromJson(Context context, String jsonText) throws Exception {
        JSONObject root = new JSONObject(jsonText);
        CricketDatabase db = CricketDatabase.getInstance(context);
        ImportResult result = new ImportResult();

        db.runInTransaction(() -> {
            Map<Long, Long> playerIdMap = new HashMap<>();

            JSONArray playersArr = root.optJSONArray("players");
            if (playersArr != null) {
                for (int i = 0; i < playersArr.length(); i++) {
                    JSONObject po = playersArr.optJSONObject(i);
                    if (po == null) continue;
                    String name = po.optString("name", "").trim();
                    if (name.isEmpty()) continue;
                    long oldId = po.optLong("id", 0L);

                    PlayerEntity existing = db.playerDao().findByNameSync(name);
                    if (existing != null) {
                        if (oldId > 0) playerIdMap.put(oldId, existing.id);
                        result.playersExisting++;
                    } else {
                        PlayerEntity np = new PlayerEntity(name, po.optLong("createdAt", System.currentTimeMillis()));
                        np.nickname = po.optString("nickname", "");
                        np.photoPath = ""; // Local file paths are device-specific
                        np.battingStyle = po.optString("battingStyle", "");
                        np.bowlingStyle = po.optString("bowlingStyle", "");
                        np.isArchived = po.optBoolean("isArchived", false);
                        long newId = db.playerDao().insert(np);
                        if (oldId > 0) playerIdMap.put(oldId, newId);
                        result.playersAdded++;
                    }
                }
            }

            List<MatchEntity> existingMatches = db.matchDao().getAllMatchesSync();
            JSONArray matchesArr = root.optJSONArray("matches");
            if (matchesArr != null) {
                for (int i = 0; i < matchesArr.length(); i++) {
                    JSONObject mo = matchesArr.optJSONObject(i);
                    if (mo == null) continue;

                    String teamA = mo.optString("teamAName", "Team A");
                    String teamB = mo.optString("teamBName", "Team B");
                    int totalOvers = mo.optInt("totalOvers", 6);
                    long createdAt = mo.optLong("createdAt", 0L);

                    boolean duplicate = false;
                    for (MatchEntity em : existingMatches) {
                        if (createdAt > 0
                                && em.createdAt == createdAt
                                && em.totalOvers == totalOvers
                                && em.teamAName.equals(teamA)
                                && em.teamBName.equals(teamB)) {
                            duplicate = true;
                            break;
                        }
                    }
                    if (duplicate) {
                        result.matchesSkipped++;
                        continue;
                    }

                    MatchEntity m = new MatchEntity();
                    m.teamAName = teamA;
                    m.teamBName = teamB;
                    m.totalOvers = totalOvers;
                    m.ballsPerOver = mo.optInt("ballsPerOver", 6);
                    m.maxOversPerBowler = mo.optInt("maxOversPerBowler", 2);
                    m.tossWinnerTeam = mo.optString("tossWinnerTeam", MatchEntity.TEAM_A);
                    m.tossDecision = mo.optString("tossDecision", MatchEntity.DECISION_BAT);
                    m.tossCallerTeam = mo.optString("tossCallerTeam", "");
                    m.tossCall = mo.optString("tossCall", "");
                    m.tossCoinResult = mo.optString("tossCoinResult", "");
                    m.status = mo.optString("status", MatchEntity.STATUS_COMPLETED);
                    m.winnerSummary = mo.optString("winnerSummary", "");
                    m.manOfTheMatchOverridePlayerId = mapId(playerIdMap, mo.optLong("manOfTheMatchOverridePlayerId", 0L));
                    m.createdAt = createdAt > 0 ? createdAt : System.currentTimeMillis();
                    m.completedAt = mo.optLong("completedAt", 0L);

                    JSONObject hro = mo.optJSONObject("houseRules");
                    if (hro != null) {
                        HouseRules hr = new HouseRules();
                        hr.strikeChangesOn1D = hro.optBoolean("strikeChangesOn1D", false);
                        hr.wideRebowl = hro.optBoolean("wideRebowl", true);
                        hr.wideRuns = hro.optInt("wideRuns", 1);
                        hr.noBallRebowl = hro.optBoolean("noBallRebowl", true);
                        hr.noBallRuns = hro.optInt("noBallRuns", 1);
                        hr.freeHitEnabled = hro.optBoolean("freeHitEnabled", true);
                        hr.lastManBatting = hro.optBoolean("lastManBatting", true);
                        hr.sixIsOut = hro.optBoolean("sixIsOut", false);
                        m.houseRules = hr;
                    }

                    long newMatchId = db.matchDao().insertMatch(m);
                    existingMatches.add(m);

                    JSONArray mpArr = mo.optJSONArray("matchPlayers");
                    if (mpArr != null) {
                        for (int j = 0; j < mpArr.length(); j++) {
                            JSONObject mpo = mpArr.optJSONObject(j);
                            if (mpo == null) continue;
                            long mappedPid = mapId(playerIdMap, mpo.optLong("playerId", 0L));
                            if (mappedPid <= 0) continue;
                            String side = mpo.optString("teamSide", MatchPlayerEntity.SIDE_A);
                            int oa = mpo.optInt("battingOrderA", j + 1);
                            int ob = mpo.optInt("battingOrderB", j + 1);
                            db.matchDao().insertMatchPlayer(new MatchPlayerEntity(newMatchId, mappedPid, side, oa, ob));
                        }
                    }

                    JSONArray innArr = mo.optJSONArray("innings");
                    if (innArr != null) {
                        for (int j = 0; j < innArr.length(); j++) {
                            JSONObject io = innArr.optJSONObject(j);
                            if (io == null) continue;
                            InningsEntity inn = new InningsEntity(
                                    newMatchId,
                                    io.optInt("inningsNumber", j + 1),
                                    io.optString("battingTeam", MatchEntity.TEAM_A),
                                    io.optString("bowlingTeam", MatchEntity.TEAM_B),
                                    mapId(playerIdMap, io.optLong("openingStrikerId", 0L)),
                                    mapId(playerIdMap, io.optLong("openingNonStrikerId", 0L)),
                                    mapId(playerIdMap, io.optLong("openingBowlerId", 0L)),
                                    io.optInt("targetRuns", 0)
                            );
                            inn.isCompleted = io.optBoolean("isCompleted", false);
                            long newInnId = db.inningsDao().insert(inn);

                            JSONArray evArr = io.optJSONArray("events");
                            if (evArr != null) {
                                for (int k = 0; k < evArr.length(); k++) {
                                    JSONObject eo = evArr.optJSONObject(k);
                                    if (eo == null) continue;
                                    BallEventEntity ev = new BallEventEntity();
                                    ev.inningsId = newInnId;
                                    ev.sequenceNumber = eo.optInt("sequenceNumber", k + 1);
                                    ev.eventType = eo.optString("eventType", BallEventEntity.EVENT_DELIVERY);
                                    ev.strikerId = mapId(playerIdMap, eo.optLong("strikerId", 0L));
                                    ev.nonStrikerId = mapId(playerIdMap, eo.optLong("nonStrikerId", 0L));
                                    ev.bowlerId = mapId(playerIdMap, eo.optLong("bowlerId", 0L));
                                    ev.runsScored = eo.optInt("runsScored", 0);
                                    ev.isDeclared = eo.optBoolean("isDeclared", false);
                                    ev.extraType = eo.optString("extraType", BallEventEntity.EXTRA_NONE);
                                    ev.extraRuns = eo.optInt("extraRuns", 0);
                                    ev.isWicket = eo.optBoolean("isWicket", false);
                                    String wt = eo.optString("wicketType", "");
                                    ev.wicketType = wt.isEmpty() ? null : wt;
                                    ev.dismissedPlayerId = mapId(playerIdMap, eo.optLong("dismissedPlayerId", 0L));
                                    ev.fielderId = mapId(playerIdMap, eo.optLong("fielderId", 0L));
                                    ev.newPlayerId = mapId(playerIdMap, eo.optLong("newPlayerId", 0L));
                                    ev.timestamp = eo.optLong("timestamp", System.currentTimeMillis());
                                    db.ballEventDao().insert(ev);
                                }
                            }
                        }
                    }
                    result.matchesAdded++;
                }
            }
        });

        return result;
    }

    private static long mapId(Map<Long, Long> map, long oldId) {
        if (oldId <= 0) return 0L;
        Long mapped = map.get(oldId);
        return mapped != null ? mapped : 0L;
    }
}
