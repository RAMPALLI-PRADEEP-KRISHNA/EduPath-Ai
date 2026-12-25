-- ============================================================================
-- Flyway Migration: V16__repair_v2_non_personality_question_options.sql
-- Purpose: Repair malformed options_json on UNI-INT-01..14 and populate
--          missing canonical mappingRaw on UNI-STU-01..09 and UNI-SIT-01..08
--          from authoritative edupath_ai_university_question_bank_v2.json.
-- Safety: Preconditions, per-row ROW_COUNT() = 1, JSON_VALID() post-checks,
--         and EXIT HANDLER ROLLBACK + RESIGNAL enforced.
-- ============================================================================

DROP PROCEDURE IF EXISTS repair_v2_non_personality_options;

DELIMITER //

CREATE PROCEDURE repair_v2_non_personality_options()
BEGIN
    DECLARE v_count INT DEFAULT 0;
    DECLARE v_invalid_json INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    -- Precondition: exactly 31 active target questions must exist
    SELECT COUNT(*) INTO v_count
    FROM questions
    WHERE active = 1
      AND question_id_code IN (
        'UNI-STU-01', 'UNI-STU-02', 'UNI-STU-03', 'UNI-STU-04', 'UNI-STU-05', 'UNI-STU-06', 'UNI-STU-07', 'UNI-STU-08', 'UNI-STU-09', 'UNI-INT-01', 'UNI-INT-02', 'UNI-INT-03', 'UNI-INT-04', 'UNI-INT-05', 'UNI-INT-06', 'UNI-INT-07', 'UNI-INT-08', 'UNI-INT-09', 'UNI-INT-10', 'UNI-INT-11', 'UNI-INT-12', 'UNI-INT-13', 'UNI-INT-14', 'UNI-SIT-01', 'UNI-SIT-02', 'UNI-SIT-03', 'UNI-SIT-04', 'UNI-SIT-05', 'UNI-SIT-06', 'UNI-SIT-07', 'UNI-SIT-08'
    );

    IF v_count <> 31 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 precondition failed: Expected exactly 31 active target questions.';
    END IF;

    START TRANSACTION;

    -- 1. Repair UNI-STU-01
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d set yourself a detailed week-by-week schedule with your own milestones, and follow it closely regardless of how the work is actually going.", "mappingRaw": "→ Structured 0.75, Planned 0.25"}, {"optionIndex": 1, "optionText": "You''d start working right away without a fixed plan, and keep adjusting your approach as you learn more about what the project actually needs.", "mappingRaw": "→ Flexible 0.75, Adaptive Response 0.25"}, {"optionIndex": 2, "optionText": "You''d break the project into clear stages — research, draft, revise, final — and fully finish each one before moving to the next, no matter how long each stage takes.", "mappingRaw": "→ Structured 0.70, Deep Exploration 0.30"}, {"optionIndex": 3, "optionText": "You''d work in bursts whenever you feel most engaged with it, letting the pace follow your energy and interest rather than a set structure.", "mappingRaw": "→ Flexible 0.75, Independent 0.25"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-STU-01' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-STU-01 update did not affect exactly 1 row.';
    END IF;

    -- 2. Repair UNI-STU-02
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d try applying the concept yourself on a small example or practice problem, just to see how it actually works when you do it.", "mappingRaw": "→ Application 0.75, Independent 0.25"}, {"optionIndex": 1, "optionText": "You''d read further into the original ideas or reasoning behind the concept, to really understand where it comes from and why it works the way it does.", "mappingRaw": "→ Theory 0.75, Deep Exploration 0.25"}, {"optionIndex": 2, "optionText": "You''d look for a real example of how this concept gets used in practice, and study how it actually plays out in that specific case.", "mappingRaw": "→ Application 0.70, Independent 0.30"}, {"optionIndex": 3, "optionText": "You''d explore how this concept connects to other ideas you''ve learned, building a broader picture of how everything fits together.", "mappingRaw": "→ Theory 0.70, Structured 0.30"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-STU-02' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-STU-02 update did not affect exactly 1 row.';
    END IF;

    -- 3. Repair UNI-STU-03
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d form a small study group and work through the material together, comparing understanding and talking through the tricky parts as you go.", "mappingRaw": "→ Collaborative 0.75, Deep Exploration 0.25"}, {"optionIndex": 1, "optionText": "You''d rather work through it entirely on your own, at your own pace, without checking in with anyone else until you''re done.", "mappingRaw": "→ Independent 0.75, Flexible 0.25"}, {"optionIndex": 2, "optionText": "You''d split the work up with a few classmates, each tackling a different part, and then combine what everyone figures out.", "mappingRaw": "→ Collaborative 0.70, Efficient Completion 0.30"}, {"optionIndex": 3, "optionText": "You''d look up your own references or resources to work through anything confusing, rather than asking classmates for help.", "mappingRaw": "→ Independent 0.70, Deep Exploration 0.30"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-STU-03' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-STU-03 update did not affect exactly 1 row.';
    END IF;

    -- 4. Repair UNI-STU-04
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d stay focused on exactly what''s required from the start, and not spend time on the side-question at all, so your effort goes toward what actually needs to be done.", "mappingRaw": "→ Efficient Completion 0.75, Structured 0.25"}, {"optionIndex": 1, "optionText": "You''d go ahead and look into the side-question anyway, out of genuine curiosity about where it leads, even though it isn''t required.", "mappingRaw": "→ Deep Exploration 0.75, Independent 0.25"}, {"optionIndex": 2, "optionText": "You''d get the required parts solid and complete, submit it, and move your attention to your other priorities.", "mappingRaw": "→ Efficient Completion 0.70, Planned 0.30"}, {"optionIndex": 3, "optionText": "You''d think through how your answer might change if one of the underlying assumptions were different, working through that variation out of curiosity even though it''s not what''s being asked.", "mappingRaw": "→ Deep Exploration 0.75, Theory 0.25"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-STU-04' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-STU-04 update did not affect exactly 1 row.';
    END IF;

    -- 5. Repair UNI-STU-05
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d start adjusting the work bit by bit as you go, changing things in the moment as you notice what the new requirements actually need.", "mappingRaw": "→ Adaptive Response 0.75, Flexible 0.25"}, {"optionIndex": 1, "optionText": "You''d sit down and rework the whole plan and timeline from scratch to fit the new requirements, then follow that new plan closely.", "mappingRaw": "→ Planned 0.75, Structured 0.25"}, {"optionIndex": 2, "optionText": "You''d actively track down exactly what''s changed — checking with the instructor or classmates — and once you have enough clarity, shift your approach in one deliberate move.", "mappingRaw": "→ Adaptive Response 0.70, Efficient Completion 0.30"}, {"optionIndex": 3, "optionText": "You''d check which parts of what''s already done still fit, and build a revised checklist to guide finishing the rest in an organized way.", "mappingRaw": "→ Planned 0.70, Deep Exploration 0.30"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-STU-05' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-STU-05 update did not affect exactly 1 row.';
    END IF;

    -- 6. Repair UNI-STU-06
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d divide your remaining time into fixed blocks — a set number of hours for each subject — and stick to that split no matter which subject feels more pressing in the moment.", "mappingRaw": "→ Structured 0.75, Planned 0.25"}, {"optionIndex": 1, "optionText": "You''d study whichever subject feels most urgent or unclear at any given moment, moving between them as your sense of what needs attention shifts.", "mappingRaw": "→ Flexible 0.75, Adaptive Response 0.25"}, {"optionIndex": 2, "optionText": "You''d switch between subjects based on your own mental energy — harder material when you''re sharpest, lighter review when you''re not — rather than following a set order.", "mappingRaw": "→ Flexible 0.70, Independent 0.30"}, {"optionIndex": 3, "optionText": "You''d fully finish one subject''s material first, working through it in a fixed order, before starting to prepare for the next one at all.", "mappingRaw": "→ Structured 0.70, Deep Exploration 0.30"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-STU-06' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-STU-06 update did not affect exactly 1 row.';
    END IF;

    -- 7. Repair UNI-STU-07
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d keep working through it on your own, trying out different interpretations until one actually makes sense.", "mappingRaw": "→ Independent 0.75, Deep Exploration 0.25"}, {"optionIndex": 1, "optionText": "You''d bring it to your professor''s office hours and talk it through with them directly.", "mappingRaw": "→ Collaborative 0.75, Theory 0.25"}, {"optionIndex": 2, "optionText": "You''d look up how similar findings have been interpreted in other published work, and reason through it yourself from there.", "mappingRaw": "→ Independent 0.70, Theory 0.30"}, {"optionIndex": 3, "optionText": "You''d compare notes with a few classmates working on similar projects, to see how your interpretations stack up against theirs.", "mappingRaw": "→ Collaborative 0.70, Deep Exploration 0.30"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-STU-07' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-STU-07 update did not affect exactly 1 row.';
    END IF;

    -- 8. Repair UNI-STU-08
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d just start using the method directly on your own project work, getting a feel for it through practice before worrying about why it works.", "mappingRaw": "→ Application 0.75, Independent 0.25"}, {"optionIndex": 1, "optionText": "You''d dig into the reasoning behind the method, tracing through the logic step by step until you understand why it actually works.", "mappingRaw": "→ Theory 0.75, Deep Exploration 0.25"}, {"optionIndex": 2, "optionText": "You''d look at a few worked examples of the method being used in similar situations, to see how it plays out in practice before trying it yourself.", "mappingRaw": "→ Application 0.70, Planned 0.30"}, {"optionIndex": 3, "optionText": "You''d compare this method to a few related approaches, to understand conceptually how they connect and why this one might be preferred.", "mappingRaw": "→ Theory 0.70, Structured 0.30"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-STU-08' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-STU-08 update did not affect exactly 1 row.';
    END IF;

    -- 9. Repair UNI-STU-09
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d focus on quickly picking up whatever practical tasks the organization needs done each week, getting them handled efficiently so you''re useful right away.", "mappingRaw": "→ Application 0.75, Efficient Completion 0.25"}, {"optionIndex": 1, "optionText": "You''d spend real time understanding the broader context and reasoning behind the organization''s work before diving into specific tasks, even if it means contributing more slowly at first.", "mappingRaw": "→ Theory 0.75, Deep Exploration 0.25"}, {"optionIndex": 2, "optionText": "You''d stay closely connected with the staff you''re working with, adjusting what you focus on week to week based on what they say is most needed.", "mappingRaw": "→ Collaborative 0.75, Adaptive Response 0.25"}, {"optionIndex": 3, "optionText": "You''d set up your own consistent weekly routine and personal goals for the practicum from the start, and use that structure to guide your contribution regardless of how the organization''s needs shift.", "mappingRaw": "→ Structured 0.75, Planned 0.25"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-STU-09' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-STU-09 update did not affect exactly 1 row.';
    END IF;

    -- 10. Repair UNI-INT-01
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "Work out how the different pieces of the registration system are connected — search, seat allocation, payment — and rethink how they should fit together so the whole process runs more smoothly.", "mappingRaw": "Technology & Computing: 0.75 | Data & Analytics: 0.25"}, {"optionIndex": 1, "optionText": "Look at how registration patterns have shifted over past years — which times, courses, or student groups create the heaviest demand — to understand where the real pressure points are.", "mappingRaw": "Data & Analytics: 0.75 | Technology & Computing: 0.25"}, {"optionIndex": 2, "optionText": "Spend time talking with students who''ve struggled with registration to understand exactly where they get stuck and how the process makes them feel, and use that to shape what an improved version should be like.", "mappingRaw": "Social & Human Services: 0.70 | Communication & Media: 0.30"}, {"optionIndex": 3, "optionText": "Come up with a small, low-cost change the team could try out with a few students right away — before committing to a bigger overhaul — just to see whether it actually helps.", "mappingRaw": "Business & Entrepreneurship: 0.70 | Practical, Skilled & Applied Work: 0.30"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-INT-01' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-INT-01 update did not affect exactly 1 row.';
    END IF;

    -- 11. Repair UNI-INT-02
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You find yourself wanting to understand exactly why the current panel-and-battery setup underperforms — tracing through how the pieces were meant to work together — and enjoy imagining a better version of the whole setup.", "mappingRaw": "Engineering & Applied Technology: 0.80 | Technology & Computing: 0.20"}, {"optionIndex": 1, "optionText": "You''d rather get your hands directly on the equipment — tracing wiring, testing connections, adjusting parts — and enjoy figuring things out through direct, physical trial and error rather than working it out on paper first.", "mappingRaw": "Practical, Skilled & Applied Work: 0.80 | Engineering & Applied Technology: 0.20"}, {"optionIndex": 2, "optionText": "You''re drawn to spending the next few weeks noticing how the station performs under different weather and usage patterns, gradually piecing together which conditions seem to matter most.", "mappingRaw": "Data & Analytics: 0.65 | Science & Research: 0.35"}, {"optionIndex": 3, "optionText": "You''re curious whether all the time and money invested in the station is actually worth it, and enjoy the kind of thinking involved in weighing costs against results to decide what should happen next.", "mappingRaw": "Finance & Economics: 0.70 | Business & Entrepreneurship: 0.30"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-INT-02' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-INT-02 update did not affect exactly 1 row.';
    END IF;

    -- 12. Repair UNI-INT-03
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You find yourself wanting to get up close with that section of the garden — comparing the soil, sunlight, and other conditions against the healthier areas — just to understand what''s actually different about it.", "mappingRaw": "Science & Research: 0.80 | Data & Analytics: 0.20"}, {"optionIndex": 1, "optionText": "You''d rather put together a simple way to keep an eye on conditions across the garden over time — moisture, sunlight, temperature — so there''s an ongoing record to look back on instead of relying on guesses.", "mappingRaw": "Technology & Computing: 0.70 | Data & Analytics: 0.30"}, {"optionIndex": 2, "optionText": "You''d rather get directly into the affected section yourself — adjusting the soil, testing out different care routines, and seeing firsthand what changes actually help the plants recover.", "mappingRaw": "Practical, Skilled & Applied Work: 0.80 | Science & Research: 0.20"}, {"optionIndex": 3, "optionText": "You''d enjoy putting together a clear account of what the group finds — through a write-up, a short presentation, or something visual — so other students and community groups can understand the problem and learn from it.", "mappingRaw": "Communication & Media: 0.80 | Social & Human Services: 0.20"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-INT-03' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-INT-03 update did not affect exactly 1 row.';
    END IF;

    -- 13. Repair UNI-INT-04
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You keep wondering whether part of the drop-off has to do with how people''s bodies respond when they jump back into activity after a long break — things like early soreness, fatigue, or getting hurt in the first few weeks — and would enjoy digging into what''s actually happening there.", "mappingRaw": "Health & Life Sciences: 0.80 | Science & Research: 0.20"}, {"optionIndex": 1, "optionText": "You''d rather build a simple way for students to find open teams, see game times, and sign up on the spot, so joining in becomes as easy as checking one place.", "mappingRaw": "Technology & Computing: 0.75 | Data & Analytics: 0.25"}, {"optionIndex": 2, "optionText": "You''re drawn to rethinking what game days actually feel like — the mix of music, mini-events, or format changes that would make people want to show up and stick around.", "mappingRaw": "Creative & Design: 0.80 | Communication & Media: 0.20"}, {"optionIndex": 3, "optionText": "You''re more interested in figuring out how to structure the season, leagues, or rewards in a way that actually keeps people motivated to keep showing up, and enjoy that kind of planning.", "mappingRaw": "Business & Entrepreneurship: 0.70 | Communication & Media: 0.30"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-INT-04' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-INT-04 update did not affect exactly 1 row.';
    END IF;

    -- 14. Repair UNI-INT-05
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "What appeals to you is putting together a simple shared list or board where people can see what''s available and claim it — something that makes the whole exchange easier to keep track of.", "mappingRaw": "Technology & Computing: 0.70 | Data & Analytics: 0.30"}, {"optionIndex": 1, "optionText": "You gravitate toward figuring out what would actually make people trust the system enough to keep using it — how to get the first few people on board, and keep it running smoothly once the novelty wears off.", "mappingRaw": "Business & Entrepreneurship: 0.70 | Communication & Media: 0.30"}, {"optionIndex": 2, "optionText": "The part that interests you most is understanding why some people are hesitant to lend their things or borrow from people they don''t know well, and figuring out what would make that feel more comfortable.", "mappingRaw": "Social & Human Services: 0.80 | Communication & Media: 0.20"}, {"optionIndex": 3, "optionText": "Given a free hand, you''d focus on setting up an actual physical drop-off and pickup point somewhere on campus — sorting items, keeping the space organized, and making sure handoffs happen smoothly.", "mappingRaw": "Practical, Skilled & Applied Work: 0.80 | Business & Entrepreneurship: 0.20"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-INT-05' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-INT-05 update did not affect exactly 1 row.';
    END IF;

    -- 15. Repair UNI-INT-06
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "It''s the tradeoffs that interest you most — weighing a big single event against several smaller ones, and using how things have gone in past years to judge which choice is actually worth it this time.", "mappingRaw": "Finance & Economics: 0.75 | Data & Analytics: 0.25"}, {"optionIndex": 1, "optionText": "You''d rather find new ways to bring in extra money or support — sponsorships, partnerships, a small fundraiser — so the club isn''t limited to just what''s already there.", "mappingRaw": "Business & Entrepreneurship: 0.75 | Finance & Economics: 0.25"}, {"optionIndex": 2, "optionText": "What catches your attention is making sure whatever the club does still feels worth showing up for — the atmosphere, the small touches that make something memorable regardless of how much was spent.", "mappingRaw": "Creative & Design: 0.70 | Communication & Media: 0.30"}, {"optionIndex": 3, "optionText": "Given the choice, you''d focus on making sure the money that is spent actually reaches the members who need it most — like covering trip costs for students who couldn''t otherwise afford them.", "mappingRaw": "Social & Human Services: 0.70 | Finance & Economics: 0.30"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-INT-06' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-INT-06 update did not affect exactly 1 row.';
    END IF;

    -- 16. Repair UNI-INT-07
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "What interests you is the logistics of actually pulling the week off smoothly — timing, spaces, making sure everything that''s supposed to happen actually happens without a hitch.", "mappingRaw": "Practical, Skilled & Applied Work: 0.70 | Business & Entrepreneurship: 0.30"}, {"optionIndex": 1, "optionText": "You''d rather focus on identifying which new students tend to feel most lost or left out during the week, and figuring out what would actually help them settle in.", "mappingRaw": "Social & Human Services: 0.80 | Communication & Media: 0.20"}, {"optionIndex": 2, "optionText": "The part that draws you in is rethinking how the whole week unfolds — the order things happen in, the small moments that stick with people, how it actually feels to walk through your first few days as a new student.", "mappingRaw": "Creative & Design: 0.75 | Communication & Media: 0.25"}, {"optionIndex": 3, "optionText": "Before deciding anything, you''d want to look at how past orientation weeks have actually gone — what students remembered, what fell flat — rather than guessing at what to change.", "mappingRaw": "Data & Analytics: 0.75 | Science & Research: 0.25"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-INT-07' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-INT-07 update did not affect exactly 1 row.';
    END IF;

    -- 17. Repair UNI-INT-08
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to look at when and how students actually use — or stop using — these programs, to spot patterns in who drops off and when, before deciding what to change.", "mappingRaw": "Data & Analytics: 0.75 | Technology & Computing: 0.25"}, {"optionIndex": 1, "optionText": "What appeals to you is rethinking how these programs are talked about and presented on campus, so that using them doesn''t feel awkward or embarrassing to admit needing.", "mappingRaw": "Communication & Media: 0.75 | Creative & Design: 0.25"}, {"optionIndex": 2, "optionText": "Given the choice, you''d focus on the practical side — figuring out better hours, locations, or a simpler pickup process that actually fits around students'' real schedules.", "mappingRaw": "Practical, Skilled & Applied Work: 0.65 | Business & Entrepreneurship: 0.35"}, {"optionIndex": 3, "optionText": "You''d want to sit down individually with students who''ve stopped using the meal-donation program, understand what''s actually stopping them — timing, not knowing how it works, discomfort asking — and help them find a way that actually fits their situation. Part of what draws you in is genuine curiosity about how something as basic as consistent meals affects someone''s energy and health over time, not just their mood in the moment.", "mappingRaw": "Social & Human Services: 0.75 | Health & Life Sciences: 0.25"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-INT-08' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-INT-08 update did not affect exactly 1 row.';
    END IF;

    -- 18. Repair UNI-INT-09
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to look at when labs are actually used throughout the day and night, to see whether the closing time really lines up with when demand genuinely drops off.", "mappingRaw": "Data & Analytics: 0.75 | Science & Research: 0.25"}, {"optionIndex": 1, "optionText": "What interests you is figuring out a practical way to keep some space open later without stretching security or staffing too thin — like a smaller, monitored area instead of the whole building.", "mappingRaw": "Practical, Skilled & Applied Work: 0.65 | Business & Entrepreneurship: 0.35"}, {"optionIndex": 2, "optionText": "You''d rather focus on making sure that whatever the university decides is explained clearly enough that people actually understand the reasoning, instead of just being handed a new rule.", "mappingRaw": "Communication & Media: 0.75 | Social & Human Services: 0.25"}, {"optionIndex": 3, "optionText": "What draws you in is weighing whether the current rule is actually fair to everyone it affects — people on different time zones, people juggling jobs, people who just work better at night — and thinking about what a genuinely consistent policy would look like.", "mappingRaw": "Law, Public Policy & Society: 0.75 | Social & Human Services: 0.25"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-INT-09' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-INT-09 update did not affect exactly 1 row.';
    END IF;

    -- 19. Repair UNI-INT-10
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d rather talk directly with students who dropped the course to hear, in their own words, what actually pushed them to quit.", "mappingRaw": "Social & Human Services: 0.70 | Communication & Media: 0.30"}, {"optionIndex": 1, "optionText": "What catches your attention is comparing this course against similar ones — same year, similar size, different instructors or times — to see what''s actually different about the pattern here, and why it might be happening.", "mappingRaw": "Data & Analytics: 0.75 | Science & Research: 0.25"}, {"optionIndex": 2, "optionText": "You''d want to look at whether something practical is getting in the way — like the course''s timing, workload pacing, or how assignments are spaced out — and see what could realistically be adjusted.", "mappingRaw": "Practical, Skilled & Applied Work: 0.65 | Business & Entrepreneurship: 0.35"}, {"optionIndex": 3, "optionText": "What interests you is rethinking how the course material itself is presented, to see whether a different approach might keep people more engaged from the start.", "mappingRaw": "Creative & Design: 0.70 | Communication & Media: 0.30"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-INT-10' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-INT-10 update did not affect exactly 1 row.';
    END IF;

    -- 20. Repair UNI-INT-11
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to get out there yourself — rearranging how the racks are used, testing different layouts, seeing firsthand what actually stops bikes from tangling and makes locking up quick.", "mappingRaw": "Practical, Skilled & Applied Work: 0.75 | Engineering & Applied Technology: 0.25"}, {"optionIndex": 1, "optionText": "You''d rather track which racks fill up fastest and when, to understand exactly where the real crunch happens throughout the day.", "mappingRaw": "Data & Analytics: 0.75 | Science & Research: 0.25"}, {"optionIndex": 2, "optionText": "What interests you is understanding why people give up and lock to the railings instead — inconvenience, unfamiliarity with the racks, something else — and what would actually change their minds.", "mappingRaw": "Social & Human Services: 0.70 | Communication & Media: 0.30"}, {"optionIndex": 3, "optionText": "You''d rather rethink the whole space — where racks should go, how it should feel to arrive and park quickly, what would make the area actually pleasant to use.", "mappingRaw": "Creative & Design: 0.75 | Business & Entrepreneurship: 0.25"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-INT-11' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-INT-11 update did not affect exactly 1 row.';
    END IF;

    -- 21. Repair UNI-INT-12
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to look at when and how often the tracker''s predictions end up wrong, to see if there''s a pattern to when it fails.", "mappingRaw": "Data & Analytics: 0.75 | Science & Research: 0.25"}, {"optionIndex": 1, "optionText": "What interests you is hearing from students who rely on the shuttle most — the ones with tight timing between classes — about exactly how the unreliability actually affects their day.", "mappingRaw": "Social & Human Services: 0.70 | Communication & Media: 0.30"}, {"optionIndex": 2, "optionText": "You''d rather dig into how the tracking system actually gets its information — signals, traffic conditions, however it''s all pieced together — and figure out where in that chain things go wrong, then think about how the pieces should connect differently.", "mappingRaw": "Technology & Computing: 0.75 | Engineering & Applied Technology: 0.25"}, {"optionIndex": 3, "optionText": "You''d rather focus on what the university should do in the meantime — clearer signage, a simple backup schedule, managing what people expect until it''s properly fixed.", "mappingRaw": "Business & Entrepreneurship: 0.60 | Practical, Skilled & Applied Work: 0.40"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-INT-12' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-INT-12 update did not affect exactly 1 row.';
    END IF;

    -- 22. Repair UNI-INT-13
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to track exactly which bins get contaminated most and when, and also pay close attention to what seems to be confusing people in the moment when they''re actually sorting something.", "mappingRaw": "Data & Analytics: 0.55 | Social & Human Services: 0.45"}, {"optionIndex": 1, "optionText": "You''re drawn to redesigning the bins and signage themselves — shape, color, placement — so that sorting correctly feels obvious without anyone needing to stop and think about it.", "mappingRaw": "Creative & Design: 0.80 | Communication & Media: 0.20"}, {"optionIndex": 2, "optionText": "You''d rather get hands-on with the actual sorting and collection process — testing different bin setups physically on-site, and thinking through how the collection mechanics could work better structurally.", "mappingRaw": "Practical, Skilled & Applied Work: 0.55 | Engineering & Applied Technology: 0.45"}, {"optionIndex": 3, "optionText": "You''re more interested in figuring out whether a small incentive or reward for sorting correctly would actually change behavior, and whether it would be worth the cost to run.", "mappingRaw": "Business & Entrepreneurship: 0.75 | Finance & Economics: 0.25"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-INT-13' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-INT-13 update did not affect exactly 1 row.';
    END IF;

    -- 23. Repair UNI-INT-14
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "What would keep you engaged is noticing small, specific ways the matching keeps missing the mark, and continuing to adjust it — one case at a time — even after the obvious fixes are already done.", "mappingRaw": "Data & Analytics: 0.70 | Technology & Computing: 0.30"}, {"optionIndex": 1, "optionText": "What would keep you engaged is continuing to check in individually with students and tutors who''ve been matched, to see how things are actually going for them over time.", "mappingRaw": "Social & Human Services: 0.75 | Communication & Media: 0.25"}, {"optionIndex": 2, "optionText": "What would keep you engaged is the ongoing task of actually keeping everything running — updating schedules, fixing small breakdowns in the process, making sure day-to-day logistics don''t quietly fall apart.", "mappingRaw": "Practical, Skilled & Applied Work: 0.70 | Business & Entrepreneurship: 0.30"}, {"optionIndex": 3, "optionText": "What would keep you engaged is continuing to find new ways to explain what the program does and why it''s worth joining, so new students keep signing up each semester even after the initial buzz fades.", "mappingRaw": "Communication & Media: 0.70 | Creative & Design: 0.30"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-INT-14' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-INT-14 update did not affect exactly 1 row.';
    END IF;

    -- 24. Repair UNI-SIT-01
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "Test each part individually to find exactly what broke", "mappingRaw": "DIAGNOSTIC_TESTING"}, {"optionIndex": 1, "optionText": "Think back to what changed since it last worked, and check that first", "mappingRaw": "RECENT_CHANGE_REVIEW"}, {"optionIndex": 2, "optionText": "Divide the recovery work among the team and coordinate who does what", "mappingRaw": "COORDINATE_TEAM"}, {"optionIndex": 3, "optionText": "Focus on what still works and rebuild the presentation around that", "mappingRaw": "REFRAME_AROUND_WORKING_PARTS"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-SIT-01' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-SIT-01 update did not affect exactly 1 row.';
    END IF;

    -- 25. Repair UNI-SIT-02
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "Start with my best guess and adjust as more information comes in", "mappingRaw": "ACT_AND_ADJUST"}, {"optionIndex": 1, "optionText": "Ask clarifying questions first, even if it takes a little longer to start", "mappingRaw": "CLARIFY_FIRST"}, {"optionIndex": 2, "optionText": "Break it into smaller parts and start with the clearest part", "mappingRaw": "STRUCTURE_AND_SEQUENCE"}, {"optionIndex": 3, "optionText": "Check with a teammate on how they''re reading the instructions before deciding your approach", "mappingRaw": "SEEK_ALIGNMENT"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-SIT-02' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-SIT-02 update did not affect exactly 1 row.';
    END IF;

    -- 26. Repair UNI-SIT-03
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "The new one, I like trying things I haven''t done before", "mappingRaw": "NOVELTY_SEEKING"}, {"optionIndex": 1, "optionText": "The familiar one, I already know I''ll genuinely enjoy it", "mappingRaw": "DEPTH_OVER_NOVELTY"}, {"optionIndex": 2, "optionText": "Depends on who else is going, that matters more to me", "mappingRaw": "SOCIALLY_CONTINGENT"}, {"optionIndex": 3, "optionText": "I''d try to combine a bit of both if possible", "mappingRaw": "INTEGRATIVE_APPROACH"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-SIT-03' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-SIT-03 update did not affect exactly 1 row.';
    END IF;

    -- 27. Repair UNI-SIT-04
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d start noting exactly when it happens — who was editing at the same time, what device or browser was being used — to look for a pattern before doing anything else.", "mappingRaw": "→ Analytical Decision-Making 0.75, Trade-off & Prioritization 0.25"}, {"optionIndex": 1, "optionText": "You''d just switch the team to a different tool for notes going forward, sidestepping the problem rather than figuring out what''s causing it.", "mappingRaw": "→ Practical Action Orientation 0.75, Trade-off & Prioritization 0.25"}, {"optionIndex": 2, "optionText": "You''d get into the habit of saving a backup copy regularly, so losing an edit here and there doesn''t matter as much, even without knowing the root cause.", "mappingRaw": "→ Practical Action Orientation 0.70, Stakeholder Awareness 0.30"}, {"optionIndex": 3, "optionText": "You''d think through a few likely explanations — like multiple people editing at once or a syncing issue — and reason out which seems most plausible given what you''ve noticed so far.", "mappingRaw": "→ Analytical Decision-Making 0.70, Stakeholder Awareness 0.30"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-SIT-04' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-SIT-04 update did not affect exactly 1 row.';
    END IF;

    -- 28. Repair UNI-SIT-05
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d reach out separately to a few different groups — students interested in big-name employers, students in more specialized majors, and students who''ve said the fair usually overlooks what they need — to understand what would actually make the event useful for each.", "mappingRaw": "→ Stakeholder Awareness 0.75, Analytical Decision-Making 0.25"}, {"optionIndex": 1, "optionText": "You''d make sure the smaller, lesser-known employers get real visibility in the best slots, since they''re easy to overlook next to bigger names but are often the most relevant fit for specific majors.", "mappingRaw": "→ Stakeholder Awareness 0.75, Trade-off & Prioritization 0.25"}, {"optionIndex": 2, "optionText": "You''d prioritize giving the best slots to whichever employers generate the most student interest or RSVPs, since that reflects what most attendees actually want.", "mappingRaw": "→ Trade-off & Prioritization 0.70, Stakeholder Awareness 0.30"}, {"optionIndex": 3, "optionText": "You''d divide the best slots evenly across employer types using a simple rule — like alternating large and small organizations — so it''s fair and easy to finalize quickly, without spending time gathering input first.", "mappingRaw": "→ Practical Action Orientation 0.75, Trade-off & Prioritization 0.25"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-SIT-05' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-SIT-05 update did not affect exactly 1 row.';
    END IF;

    -- 29. Repair UNI-SIT-06
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "You''d station yourself permanently at whichever task seems most critical — like the activity drawing the crowd — and let the other two get covered more loosely, whenever someone happens to be free.", "mappingRaw": "→ Trade-off & Prioritization 0.75, Practical Action Orientation 0.25"}, {"optionIndex": 1, "optionText": "You''d rotate between all three roles every few minutes, giving each one some attention throughout rather than fully committing to just one.", "mappingRaw": "→ Trade-off & Prioritization 0.70, Practical Action Orientation 0.30"}, {"optionIndex": 2, "optionText": "You''d quickly ask around to see if another club member nearby could jump in, so all three tasks can actually be covered properly at the same time.", "mappingRaw": "→ Trade-off & Prioritization 0.70, Stakeholder Awareness 0.30"}, {"optionIndex": 3, "optionText": "You''d keep shifting your attention to whichever task has the most people waiting or seems to matter most at that moment, adjusting continuously as the situation changes.", "mappingRaw": "→ Trade-off & Prioritization 0.75, Analytical Decision-Making 0.25"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-SIT-06' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-SIT-06 update did not affect exactly 1 row.';
    END IF;

    -- 30. Repair UNI-SIT-07
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "Change the approach right away and try something else", "mappingRaw": "Trade-off & Prioritization 0.75, Analytical Decision-Making 0.25"}, {"optionIndex": 1, "optionText": "Stay with the same approach a bit longer, sudden switching usually wastes more time", "mappingRaw": "COMMITTED_PERSISTENCE"}, {"optionIndex": 2, "optionText": "Get a second opinion before changing course", "mappingRaw": "SEEK_INPUT"}, {"optionIndex": 3, "optionText": "Pause for a bit, then decide with a clearer head", "mappingRaw": "REFLECTIVE_PAUSE"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-SIT-07' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-SIT-07 update did not affect exactly 1 row.';
    END IF;

    -- 31. Repair UNI-SIT-08
    UPDATE questions
    SET options_json = '[{"optionIndex": 0, "optionText": "Doing something I''ve been wanting to try or improve at, just for myself", "mappingRaw": "Stakeholder Awareness 0.75, Analytical Decision-Making 0.25"}, {"optionIndex": 1, "optionText": "Properly resting, with no particular activity in mind", "mappingRaw": "RESTORATIVE_REST"}, {"optionIndex": 2, "optionText": "Spending time with people I care about", "mappingRaw": "Analytical Decision-Making 0.75, Stakeholder Awareness 0.25"}, {"optionIndex": 3, "optionText": "Exploring something new, a place, hobby, or idea", "mappingRaw": "EXPLORATORY"}]',
        updated_at = NOW(6)
    WHERE question_id_code = 'UNI-SIT-08' AND active = 1;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 failed: UNI-SIT-08 update did not affect exactly 1 row.';
    END IF;

    -- Post-validation: ensure all 31 targets have valid 4-option JSON with mappingRaw
    SELECT COUNT(*) INTO v_invalid_json
    FROM questions
    WHERE active = 1
      AND question_id_code IN (
        'UNI-STU-01', 'UNI-STU-02', 'UNI-STU-03', 'UNI-STU-04', 'UNI-STU-05', 'UNI-STU-06', 'UNI-STU-07', 'UNI-STU-08', 'UNI-STU-09', 'UNI-INT-01', 'UNI-INT-02', 'UNI-INT-03', 'UNI-INT-04', 'UNI-INT-05', 'UNI-INT-06', 'UNI-INT-07', 'UNI-INT-08', 'UNI-INT-09', 'UNI-INT-10', 'UNI-INT-11', 'UNI-INT-12', 'UNI-INT-13', 'UNI-INT-14', 'UNI-SIT-01', 'UNI-SIT-02', 'UNI-SIT-03', 'UNI-SIT-04', 'UNI-SIT-05', 'UNI-SIT-06', 'UNI-SIT-07', 'UNI-SIT-08'
      )
      AND (
          JSON_VALID(options_json) = 0
          OR JSON_LENGTH(options_json) <> 4
          OR options_json NOT LIKE '%"mappingRaw"%'
      );

    IF v_invalid_json <> 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V16 post-validation failed: Invalid JSON or missing mappingRaw.';
    END IF;

    COMMIT;
END //

DELIMITER ;

CALL repair_v2_non_personality_options();

DROP PROCEDURE IF EXISTS repair_v2_non_personality_options;
