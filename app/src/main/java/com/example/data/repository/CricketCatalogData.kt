package com.example.data.repository

import com.example.data.model.BatterStat
import com.example.data.model.BowlerStat
import com.example.data.model.CommentaryBall
import com.example.data.model.CricketMatch
import com.example.data.model.HeadToHeadSummary
import com.example.data.model.MatchAnalyticsData
import com.example.data.model.MatchCategory
import com.example.data.model.MatchStatus
import com.example.data.model.NewsArticle
import com.example.data.model.OverRuns
import com.example.data.model.PlayerProfile
import com.example.data.model.TeamScore
import com.example.data.model.TeamTintKey
import com.example.data.model.TournamentSeries
import com.example.data.model.TournamentStanding
import com.example.data.model.WagonShot

object CricketCatalogData {
  val availableTeams: List<String> =
    listOf("India", "RCB", "Australia", "England", "CSK", "MI", "South Africa", "New Zealand", "Pakistan", "Sri Lanka")

  val matches: List<CricketMatch> =
    listOf(
      CricketMatch(
        id = "ind_aus_3rd_t20i",
        title = "IND vs AUS · 3rd T20I · MCG",
        seriesName = "India Tour of Australia 2026",
        venue = "Melbourne Cricket Ground",
        formatLabel = "T20I",
        categories = listOf(MatchCategory.ALL, MatchCategory.INTERNATIONAL),
        status = MatchStatus.LIVE,
        statusBadge = "LIVE",
        teamA = TeamScore("IND", "India", "IN", runs = 184, wickets = 4, overs = "17.3", tintKey = TeamTintKey.INDIA),
        teamB = TeamScore("AUS", "Australia", "AU", runs = 198, wickets = 6, overs = "20.0", tintKey = TeamTintKey.AUSTRALIA),
        summaryLine = "India need 15 runs in 15 balls",
        crr = "10.51",
        rrr = "6.00",
        recentBalls = listOf("1", "4", "W", "6", "1", "2"),
        keyPerformers = "Kohli 68*(39) · Starc 2/34",
        featured = true,
        battingCard =
          listOf(
            BatterStat("Virat Kohli", 68, 39, 7, 2, "not out", isNotOut = true),
            BatterStat("Suryakumar Yadav", 44, 24, 5, 2, "c Inglis b Starc"),
            BatterStat("Yashasvi Jaiswal", 36, 20, 4, 2, "b Hazlewood"),
            BatterStat("Hardik Pandya", 19, 10, 1, 2, "not out", isNotOut = true),
            BatterStat("Rishabh Pant", 12, 9, 2, 0, "c Maxwell b Zampa"),
          ),
        bowlingCard =
          listOf(
            BowlerStat("M. Starc", "3.3", 0, 34, 2),
            BowlerStat("J. Hazlewood", "4.0", 0, 31, 1),
            BowlerStat("A. Zampa", "4.0", 0, 42, 1),
            BowlerStat("P. Cummins", "4.0", 0, 45, 0),
          ),
        commentary =
          listOf(
            CommentaryBall("17.3", "Starc to Kohli, lofted inside-out over extra cover for SIX! Massive roar under the MCG floodlights.", "6"),
            CommentaryBall("17.2", "Full yorker on off, Pandya jams it down to long-off for a single.", "1"),
            CommentaryBall("17.1", "Short of a length, tucked cleanly into the mid-wicket pocket for a brace.", "2"),
            CommentaryBall("16.6", "Zampa beats Pant in flight, thick edge straight to Maxwell at short third! WICKET.", "W"),
            CommentaryBall("16.5", "Kohli rocks back and threads a crisp four past backward point.", "4"),
          ),
        analytics =
          MatchAnalyticsData(
            wagonWheelShots =
              listOf(
                WagonShot(25f, 0.92f, 6),
                WagonShot(58f, 0.78f, 4),
                WagonShot(105f, 0.55f, 2),
                WagonShot(145f, 0.85f, 4),
                WagonShot(200f, 0.96f, 6),
                WagonShot(238f, 0.74f, 4),
                WagonShot(295f, 0.82f, 4),
                WagonShot(332f, 0.90f, 6),
              ),
            manhattanOvers =
              listOf(
                OverRuns(1, 8, 0), OverRuns(2, 12, 0), OverRuns(3, 14, 1), OverRuns(4, 9, 0),
                OverRuns(5, 11, 0), OverRuns(6, 15, 0), OverRuns(7, 7, 1), OverRuns(8, 8, 0),
                OverRuns(9, 10, 0), OverRuns(10, 12, 0), OverRuns(11, 9, 1), OverRuns(12, 11, 0),
                OverRuns(13, 13, 0), OverRuns(14, 8, 0), OverRuns(15, 14, 0), OverRuns(16, 11, 1),
                OverRuns(17, 12, 0),
              ),
            wormTeamA = listOf(0 to 0, 3 to 34, 6 to 69, 9 to 94, 12 to 126, 15 to 161, 17 to 184),
            wormTeamB = listOf(0 to 0, 3 to 29, 6 to 58, 9 to 88, 12 to 118, 15 to 150, 17 to 171, 20 to 198),
            momentumByOver = listOf(0.2f, 0.4f, -0.3f, 0.1f, 0.5f, 0.7f, -0.4f, 0.1f, 0.3f, 0.5f, -0.2f, 0.4f, 0.6f, 0.2f, 0.8f, -0.1f, 0.75f),
            h2hSummary =
              HeadToHeadSummary(
                teamACode = "IND",
                teamBCode = "AUS",
                totalMatches = 34,
                teamAWins = 20,
                teamBWins = 12,
                noResult = 2,
                avgFirstInningsScore = 179,
                highestChase = "209/8 at Visakhapatnam",
                momentumNote = "India win probability rose to 84% after Kohli's 17th-over boundary burst.",
              ),
          ),
      ),
      CricketMatch(
        id = "eng_sa_2nd_odi",
        title = "ENG vs SA · 2nd ODI",
        seriesName = "South Africa Tour of England 2026",
        venue = "Lord's Cricket Ground",
        formatLabel = "ODI",
        categories = listOf(MatchCategory.ALL, MatchCategory.INTERNATIONAL, MatchCategory.ODI),
        status = MatchStatus.LIVE,
        statusBadge = "LIVE",
        teamA = TeamScore("ENG", "England", "ENG", runs = 242, wickets = 5, overs = "41.2", tintKey = TeamTintKey.ENGLAND),
        teamB = TeamScore("SA", "South Africa", "SA", yetToBat = true, tintKey = TeamTintKey.SOUTH_AFRICA),
        summaryLine = "CRR 5.85 · England elected to bat",
        crr = "5.85",
        recentBalls = listOf("1", "0", "4", "1", "2", "1"),
        keyPerformers = "Root 89(94) · Rabada 2/46",
        battingCard =
          listOf(
            BatterStat("Joe Root", 89, 94, 8, 1, "not out", isNotOut = true),
            BatterStat("Harry Brook", 62, 51, 6, 2, "c Klaasen b Rabada"),
            BatterStat("Jos Buttler", 38, 30, 3, 1, "not out", isNotOut = true),
          ),
        bowlingCard =
          listOf(
            BowlerStat("K. Rabada", "8.2", 0, 46, 2),
            BowlerStat("K. Maharaj", "9.0", 1, 41, 1),
          ),
        commentary =
          listOf(
            CommentaryBall("41.2", "Rabada angles it across off, Root steers deftly behind square for one.", "1"),
            CommentaryBall("41.1", "Driven fiercely through extra cover for four by Buttler!", "4"),
          ),
        analytics =
          MatchAnalyticsData(
            wagonWheelShots = listOf(WagonShot(40f, 0.85f, 4), WagonShot(135f, 0.72f, 4), WagonShot(255f, 0.91f, 6), WagonShot(310f, 0.65f, 2)),
            manhattanOvers = (1..15).map { OverRuns(it, 4 + (it % 7), if (it % 5 == 0) 1 else 0) },
            wormTeamA = listOf(0 to 0, 10 to 56, 20 to 114, 30 to 171, 41 to 242),
            wormTeamB = emptyList(),
            momentumByOver = listOf(0.2f, 0.3f, 0.1f, -0.3f, 0.4f, 0.5f, 0.2f, 0.6f, 0.3f, 0.4f),
            h2hSummary =
              HeadToHeadSummary(
                teamACode = "ENG",
                teamBCode = "SA",
                totalMatches = 70,
                teamAWins = 31,
                teamBWins = 34,
                noResult = 5,
                avgFirstInningsScore = 278,
                highestChase = "348/4 at Bloemfontein",
                momentumNote = "Root's 94-ball stay anchors England toward a projected 312 total.",
              ),
          ),
      ),
      CricketMatch(
        id = "ipl_2026_csk_mi",
        title = "IPL 2026 · Match 24 · Chennai",
        seriesName = "IPL 2026",
        venue = "M. A. Chidambaram Stadium, Chennai",
        formatLabel = "T20 League",
        categories = listOf(MatchCategory.ALL, MatchCategory.T20_LEAGUES),
        status = MatchStatus.LIVE,
        statusBadge = "LIVE",
        teamA = TeamScore("MI", "Mumbai Indians", "MI", runs = 112, wickets = 3, overs = "12.4", tintKey = TeamTintKey.MI),
        teamB = TeamScore("CSK", "Chennai Super Kings", "CSK", runs = 183, wickets = 7, overs = "20.0", tintKey = TeamTintKey.CSK),
        summaryLine = "MI need 72 runs in 44 balls · RRR 9.81",
        crr = "8.84",
        rrr = "9.81",
        recentBalls = listOf("4", "1", "6", "0", "1", "4"),
        keyPerformers = "Tilak Varma 54*(31) · Pathirana 2/22",
        battingCard =
          listOf(
            BatterStat("Tilak Varma", 54, 31, 5, 3, "not out", isNotOut = true),
            BatterStat("Suryakumar Yadav", 29, 19, 3, 1, "c Jadeja b Pathirana"),
          ),
        bowlingCard =
          listOf(
            BowlerStat("M. Pathirana", "2.4", 0, 22, 2),
            BowlerStat("R. Jadeja", "3.0", 0, 21, 1),
          ),
        commentary =
          listOf(
            CommentaryBall("12.4", "Low full toss from Pathirana, Tilak whips it past square leg for four!", "4"),
            CommentaryBall("12.3", "Pace off, defended to cover for a brisk single.", "1"),
          ),
        analytics =
          MatchAnalyticsData(
            wagonWheelShots = listOf(WagonShot(75f, 0.95f, 6), WagonShot(170f, 0.85f, 4), WagonShot(265f, 0.9f, 6)),
            manhattanOvers = (1..12).map { OverRuns(it, 6 + (it % 8), if (it == 4 || it == 9) 1 else 0) },
            wormTeamA = listOf(0 to 0, 4 to 36, 8 to 71, 12 to 112),
            wormTeamB = listOf(0 to 0, 4 to 33, 8 to 68, 12 to 106, 16 to 144, 20 to 183),
            momentumByOver = listOf(0.3f, 0.2f, -0.2f, -0.4f, 0.5f, 0.4f, 0.1f, 0.6f, -0.3f, 0.4f, 0.5f, 0.6f),
            h2hSummary =
              HeadToHeadSummary(
                teamACode = "MI",
                teamBCode = "CSK",
                totalMatches = 39,
                teamAWins = 21,
                teamBWins = 18,
                noResult = 0,
                avgFirstInningsScore = 174,
                highestChase = "219/6 at Delhi",
                momentumNote = "Death-over yorkers at Chepauk keep CSK slightly ahead on win probability.",
              ),
          ),
      ),
      CricketMatch(
        id = "rcb_kkr_womens_t20",
        title = "RCB-W vs MI-W · WPL Qualifier",
        seriesName = "Women's Premier League",
        venue = "M. Chinnaswamy Stadium",
        formatLabel = "T20",
        categories = listOf(MatchCategory.ALL, MatchCategory.WOMENS, MatchCategory.T20_LEAGUES),
        status = MatchStatus.LIVE,
        statusBadge = "LIVE",
        teamA = TeamScore("RCB", "Royal Challengers Bengaluru", "RCB", runs = 156, wickets = 2, overs = "16.1", tintKey = TeamTintKey.RCB),
        teamB = TeamScore("MI", "Mumbai Indians", "MI", runs = 169, wickets = 5, overs = "20.0", tintKey = TeamTintKey.MI),
        summaryLine = "RCB-W need 14 runs in 23 balls · RRR 3.65",
        crr = "9.64",
        rrr = "3.65",
        recentBalls = listOf("4", "2", "1", "4", "1"),
        keyPerformers = "Mandhana 74*(46) · Perry 48*(31)",
      ),
      CricketMatch(
        id = "nz_pak_1st_test",
        title = "NZ vs PAK · 1st Test",
        seriesName = "Pakistan Tour of New Zealand",
        venue = "Basin Reserve, Wellington",
        formatLabel = "TEST SERIES",
        categories = listOf(MatchCategory.ALL, MatchCategory.INTERNATIONAL, MatchCategory.TEST),
        status = MatchStatus.UPCOMING,
        statusBadge = "19:30",
        teamA = TeamScore("NZ", "New Zealand", "NZ", yetToBat = true, tintKey = TeamTintKey.NZ),
        teamB = TeamScore("PAK", "Pakistan", "PAK", yetToBat = true, tintKey = TeamTintKey.PAK),
        summaryLine = "Basin Reserve, Wellington · Starts in 3h 10m",
        startTime = "19:30",
      ),
      CricketMatch(
        id = "metro_titans_strikers",
        title = "Metro Titans vs Strikers",
        seriesName = "Local Club T20",
        venue = "Oval Ground 2",
        formatLabel = "LOCAL CLUB",
        categories = listOf(MatchCategory.ALL, MatchCategory.DOMESTIC),
        status = MatchStatus.UPCOMING,
        statusBadge = "Tomorrow, 09:00",
        teamA = TeamScore("MT", "Metro Titans", "MT", yetToBat = true, tintKey = TeamTintKey.CLUB),
        teamB = TeamScore("STK", "Strikers", "STK", yetToBat = true, tintKey = TeamTintKey.RCB),
        summaryLine = "Local Club T20 · Oval Ground 2",
        startTime = "Tomorrow, 09:00",
        isLocalClub = true,
      ),
      CricketMatch(
        id = "sl_ban_2nd_t20i",
        title = "SL vs BAN · 2nd T20I · Colombo",
        seriesName = "Bangladesh Tour of Sri Lanka",
        venue = "R. Premadasa Stadium, Colombo",
        formatLabel = "T20I",
        categories = listOf(MatchCategory.ALL, MatchCategory.INTERNATIONAL),
        status = MatchStatus.COMPLETED,
        statusBadge = "FINAL",
        teamA = TeamScore("SL", "Sri Lanka", "SL", runs = 166, wickets = 4, overs = "18.5", tintKey = TeamTintKey.SL),
        teamB = TeamScore("BAN", "Bangladesh", "BAN", runs = 162, wickets = 7, overs = "20.0", tintKey = TeamTintKey.BAN),
        summaryLine = "Sri Lanka won by 6 wickets",
        potm = "POTM: P. Nissanka",
        keyPerformers = "P. Nissanka 78(49) · Hasaranga 3/24",
      ),
    )

  val seriesList: List<TournamentSeries> =
    listOf(
      TournamentSeries(
        id = "ipl_2026",
        name = "IPL 2026",
        formatTag = "T20",
        subtitle = "10 teams · Points table",
        seasonSummary = "Playoff race intensifies in Chennai and Bengaluru as net run rates separate the top four.",
        fixtureNote = "Next: CSK vs MI (Live) · RCB vs GT (Tomorrow 19:30)",
        standings =
          listOf(
            TournamentStanding(1, "RCB", "Royal Challengers Bengaluru", 8, 6, 2, 12, "+0.842", TeamTintKey.RCB),
            TournamentStanding(2, "CSK", "Chennai Super Kings", 8, 5, 3, 10, "+0.614", TeamTintKey.CSK),
            TournamentStanding(3, "MI", "Mumbai Indians", 8, 5, 3, 10, "+0.391", TeamTintKey.MI),
            TournamentStanding(4, "SRH", "Sunrisers Hyderabad", 8, 4, 4, 8, "+0.118", TeamTintKey.AUSTRALIA),
            TournamentStanding(5, "KKR", "Kolkata Knight Riders", 8, 4, 4, 8, "-0.095", TeamTintKey.INDIA),
          ),
      ),
      TournamentSeries(
        id = "champions_cup",
        name = "Champions Cup",
        formatTag = "ODI",
        subtitle = "8 nations · Group stage",
        seasonSummary = "Two groups of four battle for semi-final seeding under floodlights.",
        fixtureNote = "Next: IND vs NZ · ENG vs AUS",
        standings =
          listOf(
            TournamentStanding(1, "IND", "India", 3, 3, 0, 6, "+1.420", TeamTintKey.INDIA),
            TournamentStanding(2, "AUS", "Australia", 3, 2, 1, 4, "+0.680", TeamTintKey.AUSTRALIA),
            TournamentStanding(3, "SA", "South Africa", 3, 2, 1, 4, "+0.310", TeamTintKey.SOUTH_AFRICA),
            TournamentStanding(4, "ENG", "England", 3, 1, 2, 2, "-0.415", TeamTintKey.ENGLAND),
          ),
      ),
    )

  val trendingPlayers: List<PlayerProfile> =
    listOf(
      PlayerProfile(
        id = "virat_kohli",
        initials = "VK",
        name = "Virat Kohli",
        teamName = "India · RCB",
        role = "Top-Order Batter",
        liveHighlight = "68*(39) live",
        matches = 295,
        runs = 13906,
        average = "58.18",
        strikeRate = "138.4",
        wickets = 9,
        economy = "6.22",
        recentScores = listOf(68, 82, 41, 103, 55),
        vsOpponentsNote = "Averages 64.2 in successful T20I chases against Australia.",
        tintKey = TeamTintKey.INDIA,
      ),
      PlayerProfile(
        id = "jasprit_bumrah",
        initials = "JB",
        name = "J. Bumrah",
        teamName = "India · MI",
        role = "Right-Arm Fast Bowler",
        liveHighlight = "14 wkts · IPL",
        matches = 138,
        runs = 148,
        average = "19.84",
        strikeRate = "14.2",
        wickets = 179,
        economy = "6.18",
        recentScores = listOf(3, 2, 4, 1, 3),
        vsOpponentsNote = "Death-overs economy of 5.45 in IPL 2026 is best in the league.",
        tintKey = TeamTintKey.MI,
      ),
      PlayerProfile(
        id = "smriti_mandhana",
        initials = "SM",
        name = "Smriti Mandhana",
        teamName = "India · RCB-W",
        role = "Opening Batter",
        liveHighlight = "74*(46) live",
        matches = 145,
        runs = 4720,
        average = "44.90",
        strikeRate = "131.6",
        wickets = 0,
        economy = "-",
        recentScores = listOf(74, 51, 29, 88, 63),
        vsOpponentsNote = "Highest powerplay strike rate among WPL openers this season.",
        tintKey = TeamTintKey.RCB,
      ),
      PlayerProfile(
        id = "mitchell_starc",
        initials = "MS",
        name = "Mitchell Starc",
        teamName = "Australia",
        role = "Left-Arm Fast Bowler",
        liveHighlight = "2/34 · MCG",
        matches = 124,
        runs = 610,
        average = "22.14",
        strikeRate = "16.8",
        wickets = 241,
        economy = "7.45",
        recentScores = listOf(2, 3, 1, 2, 4),
        vsOpponentsNote = "Strikes every 13.4 deliveries in the opening powerplay.",
        tintKey = TeamTintKey.AUSTRALIA,
      ),
    )

  val newsArticles: List<NewsArticle> =
    listOf(
      NewsArticle(
        id = "melbourne_pitch_report",
        categoryTag = "MATCH PREVIEW",
        timeAgo = "22 MIN AGO",
        headline = "Melbourne pitch report: pace and bounce set for final-over thriller",
        summary = "Ground curators expect true carry under lights as India chase 199 against Australia.",
        author = "WicketX Editorial Desk",
        venueTag = "MCG, Melbourne",
        bodyParagraphs =
          listOf(
            "A crisp 4mm grass covering at the Melbourne Cricket Ground has offered true bounce throughout the evening, rewarding bold strokeplay on the up while still giving fast bowlers late seam movement.",
            "With dew settling lightly onto the outfield after the drinks break, chasing sides have found clean hitting down the ground easier against full-length deliveries.",
            "India's chase of 199 hinges on Virat Kohli's control through the middle overs and Hardik Pandya's power in the final three overs against Mitchell Starc and Josh Hazlewood.",
          ),
      ),
      NewsArticle(
        id = "chennai_death_yorkers",
        categoryTag = "IPL UPDATES",
        timeAgo = "1 HR AGO",
        headline = "Death-over yorkers swing momentum in Chennai",
        summary = "Tight lines outside off stump keep Chepauk fans on edge heading into the final seven overs.",
        author = "R. Subramanian",
        venueTag = "Chepauk, Chennai",
        bodyParagraphs =
          listOf(
            "On a dry surface that traditionally slows down under lights, Chennai Super Kings have leaned heavily on wide yorkers and disguised slower balls to pull back Mumbai Indians' run rate.",
            "Matheesha Pathirana's slingy release point from wide of the crease continues to challenge batters looking to access the square leg boundary.",
            "With Mumbai needing 72 from 44 balls, Tilak Varma's ability to manipulate spin alongside pace will decide whether the visitors pull off a memorable chase.",
          ),
      ),
      NewsArticle(
        id = "wellington_basin_reserve_test",
        categoryTag = "TEST CRICKET",
        timeAgo = "3 HRS AGO",
        headline = "Green-top seamers loom large ahead of Basin Reserve opener",
        summary = "New Zealand and Pakistan weigh four-pronged pace attacks in gusty Wellington conditions.",
        author = "A. Henderson",
        venueTag = "Wellington",
        bodyParagraphs =
          listOf(
            "Classic Wellington winds and an overcast forecast have captains eyeing the toss closely ahead of the first Test between New Zealand and Pakistan.",
            "Both camps spent extended morning sessions testing new-ball swing and slip catching drills under blustery skies.",
          ),
      ),
    )
}
