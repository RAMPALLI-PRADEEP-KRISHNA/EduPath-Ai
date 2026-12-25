-- ============================================================================
-- Flyway Migration: V15__repair_v2_personality_and_mr_question_options.sql
-- Purpose: Repair missing mappingRaw on UNI-PER-01..12 and repair malformed
--          double-quote JSON on UNI-MR-01.
-- Author: EduPath AI Phase 2F-45 Repair Design
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Repair UNI-PER-01 options_json (adds verified canonical RIASEC mappings)
-- ----------------------------------------------------------------------------
UPDATE questions
SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to work through the equipment methodically yourself — checking each component in order, testing connections, trying fixes one at a time until something works.", "mappingRaw": "R: 0.75 | C: 0.25"}, {"optionIndex": 1, "optionText": "You''d rather step back and think about what might be causing this pattern in the first place — considering a few different explanations before deciding which one seems most likely.", "mappingRaw": "I: 0.75 | A: 0.25"}, {"optionIndex": 2, "optionText": "You''d want to talk to the people who use the equipment most often, to understand exactly when and how the problem tends to show up, before figuring out what''s really going on.", "mappingRaw": "I: 0.70 | S: 0.30"}, {"optionIndex": 3, "optionText": "You''d want to just dive in and start trying different fixes right away, getting whoever''s around to help test things out quickly.", "mappingRaw": "R: 0.70 | E: 0.30"}]',
    updated_at = NOW(6)
WHERE question_id_code = 'UNI-PER-01';

-- ----------------------------------------------------------------------------
-- Repair UNI-PER-02 options_json (adds verified canonical RIASEC mappings)
-- ----------------------------------------------------------------------------
UPDATE questions
SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to set up one clear, consistent template that everyone follows exactly, so every piece looks and reads the same way no matter who makes it.", "mappingRaw": "C: 0.75 | E: 0.25"}, {"optionIndex": 1, "optionText": "You''d rather experiment with a genuinely different look and voice for the material — trying out a few directions until one actually feels right, checking with a few people what resonates.", "mappingRaw": "A: 0.75 | S: 0.25"}, {"optionIndex": 2, "optionText": "You''d want to make sure every version follows the same accurate format — consistent headers, correct information, uniform structure across every single piece.", "mappingRaw": "C: 0.80 | R: 0.20"}, {"optionIndex": 3, "optionText": "You''d rather treat it as an open question — maybe a completely different format altogether — exploring a few real alternatives instead of just tweaking what already exists.", "mappingRaw": "A: 0.70 | I: 0.30"}]',
    updated_at = NOW(6)
WHERE question_id_code = 'UNI-PER-02';

-- ----------------------------------------------------------------------------
-- Repair UNI-PER-03 options_json (adds verified canonical RIASEC mappings)
-- ----------------------------------------------------------------------------
UPDATE questions
SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to figure out exactly what''s blocking progress right now, then line up the specific people, tools, or next steps needed to get things moving again.", "mappingRaw": "E: 0.75 | C: 0.25"}, {"optionIndex": 1, "optionText": "You''d want to set up a simple way for the team to actually communicate and coordinate with each other — like a shared way to post updates or divide next steps — so working together doesn''t depend on someone chasing people down individually.", "mappingRaw": "S: 0.75 | C: 0.25"}, {"optionIndex": 2, "optionText": "You''d want to teach the teammates who are stuck exactly how to approach their part of the work, walking them through it step by step until they can handle it confidently on their own.", "mappingRaw": "S: 0.75 | I: 0.25"}, {"optionIndex": 3, "optionText": "You''d rather get in front of the team and rally everyone around why this project actually matters, getting people re-energized to push forward together.", "mappingRaw": "E: 0.70 | A: 0.30"}]',
    updated_at = NOW(6)
WHERE question_id_code = 'UNI-PER-03';

-- ----------------------------------------------------------------------------
-- Repair UNI-PER-04 options_json (adds verified canonical RIASEC mappings)
-- ----------------------------------------------------------------------------
UPDATE questions
SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to physically check the room during a session when it happens — vents, wiring, nearby equipment — to narrow down where it''s actually coming from.", "mappingRaw": "I: 0.70 | R: 0.30"}, {"optionIndex": 1, "optionText": "You''re more drawn to turning this into something fun — a short video or a creative write-up exploring the mystery, getting other students curious about it too.", "mappingRaw": "A: 0.75 | S: 0.25"}, {"optionIndex": 2, "optionText": "You''d want to log exactly when it''s been reported — which days, times, class sizes, weather — building a careful record before drawing any conclusions.", "mappingRaw": "I: 0.70 | C: 0.30"}, {"optionIndex": 3, "optionText": "You''re drawn to imagining a few wildly different, entertaining explanations for what''s causing it, and pitching the best one as a mini campus legend worth spreading.", "mappingRaw": "A: 0.75 | E: 0.25"}]',
    updated_at = NOW(6)
WHERE question_id_code = 'UNI-PER-04';

-- ----------------------------------------------------------------------------
-- Repair UNI-PER-05 options_json (adds verified canonical RIASEC mappings)
-- ----------------------------------------------------------------------------
UPDATE questions
SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to set up a clear sign-up and tool-checkout system, so everyone knows what''s available and when, and nothing goes missing without record.", "mappingRaw": "C: 0.75 | E: 0.25"}, {"optionIndex": 1, "optionText": "You''d want to physically reorganize the tools and materials yourself — testing different layouts until things are easy to find and grab mid-session.", "mappingRaw": "R: 0.75 | I: 0.25"}, {"optionIndex": 2, "optionText": "You''d want to actually run a session using a different approach yourself — trying it out hands-on to see whether it genuinely runs more smoothly before suggesting it to everyone else.", "mappingRaw": "R: 0.70 | E: 0.30"}, {"optionIndex": 3, "optionText": "You''d want to write up a clear step-by-step process that everyone follows in the same order, so results stay consistent no matter who''s running the session.", "mappingRaw": "C: 0.75 | S: 0.25"}]',
    updated_at = NOW(6)
WHERE question_id_code = 'UNI-PER-05';

-- ----------------------------------------------------------------------------
-- Repair UNI-PER-06 options_json (adds verified canonical RIASEC mappings)
-- ----------------------------------------------------------------------------
UPDATE questions
SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to sit down and re-explain the concept yourself, trying different examples and analogies until it actually clicks for people.", "mappingRaw": "S: 0.75 | A: 0.25"}, {"optionIndex": 1, "optionText": "You''d want to look through the kinds of mistakes students keep making on this topic, to pinpoint exactly which part of it is causing the confusion.", "mappingRaw": "I: 0.75 | C: 0.25"}, {"optionIndex": 2, "optionText": "You''d want to set up a structure where students explain the topic to each other in small groups, since talking it through with peers often works better than another lecture.", "mappingRaw": "S: 0.70 | E: 0.30"}, {"optionIndex": 3, "optionText": "You''d rather dig into why this particular topic tends to be hard in general — comparing how different sources or courses explain it — to understand what''s genuinely tricky about it.", "mappingRaw": "I: 0.70 | A: 0.30"}]',
    updated_at = NOW(6)
WHERE question_id_code = 'UNI-PER-06';

-- ----------------------------------------------------------------------------
-- Repair UNI-PER-07 options_json (adds verified canonical RIASEC mappings)
-- ----------------------------------------------------------------------------
UPDATE questions
SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to shape the overall idea and story behind it — what it''s really about, what makes it feel different from anything else on campus.", "mappingRaw": "A: 0.75 | I: 0.25"}, {"optionIndex": 1, "optionText": "You''d want to get out there and recruit people to actually be part of it — building a team and getting others genuinely excited to help make it happen.", "mappingRaw": "E: 0.75 | S: 0.25"}, {"optionIndex": 2, "optionText": "You''d rather focus on lining up what''s actually needed to make it happen — funding, permissions, partnerships, the practical pieces that let the idea move forward.", "mappingRaw": "E: 0.70 | C: 0.30"}, {"optionIndex": 3, "optionText": "You''d rather focus on what it actually feels like to experience it firsthand — designing the specific moments, format, or interactions people will have with it.", "mappingRaw": "A: 0.70 | S: 0.30"}]',
    updated_at = NOW(6)
WHERE question_id_code = 'UNI-PER-07';

-- ----------------------------------------------------------------------------
-- Repair UNI-PER-08 options_json (adds verified canonical RIASEC mappings)
-- ----------------------------------------------------------------------------
UPDATE questions
SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to design a clear, simple format for how information should be entered from now on, so this kind of mismatch stops happening going forward.", "mappingRaw": "C: 0.75 | A: 0.25"}, {"optionIndex": 1, "optionText": "You''d want to go through the records and map out exactly where the inconsistencies cluster — certain years, certain categories, certain types of entries — before deciding what to do about it.", "mappingRaw": "I: 0.75 | E: 0.25"}, {"optionIndex": 2, "optionText": "You''d rather go through the records methodically, organizing everything into a clear, consistent structure and verifying every entry against its original source until the whole set is reliably accurate.", "mappingRaw": "C: 0.75 | R: 0.25"}, {"optionIndex": 3, "optionText": "You''d rather trace back how this actually started — what changed in the process, or where the handoff between people broke down — to understand the real root cause.", "mappingRaw": "I: 0.70 | S: 0.30"}]',
    updated_at = NOW(6)
WHERE question_id_code = 'UNI-PER-08';

-- ----------------------------------------------------------------------------
-- Repair UNI-PER-09 options_json (adds verified canonical RIASEC mappings)
-- ----------------------------------------------------------------------------
UPDATE questions
SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to step back and rework the plan — figuring out what can be cut, reordered, or fast-tracked, and getting everyone aligned on the new timeline.", "mappingRaw": "E: 0.75 | C: 0.25"}, {"optionIndex": 1, "optionText": "You''d want to get hands-on with the specific part that''s stuck, testing different fixes yourself until it actually works.", "mappingRaw": "R: 0.75 | I: 0.25"}, {"optionIndex": 2, "optionText": "You''d rather just start building the remaining pieces yourself, working through them one at a time until the physical work is caught up.", "mappingRaw": "R: 0.70 | C: 0.30"}, {"optionIndex": 3, "optionText": "You''d want to bring in more people or reassign who''s doing what, so there''s simply more hands moving the project forward.", "mappingRaw": "E: 0.75 | S: 0.25"}]',
    updated_at = NOW(6)
WHERE question_id_code = 'UNI-PER-09';

-- ----------------------------------------------------------------------------
-- Repair UNI-PER-10 options_json (adds verified canonical RIASEC mappings)
-- ----------------------------------------------------------------------------
UPDATE questions
SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to rethink the whole concept of the event — what it''s actually about and why someone would want to be there in the first place.", "mappingRaw": "A: 0.75 | I: 0.25"}, {"optionIndex": 1, "optionText": "You''d want to talk directly with students who don''t usually come, to understand specifically what''s kept them away, and adjust what the event actually offers based on that.", "mappingRaw": "S: 0.75 | I: 0.25"}, {"optionIndex": 2, "optionText": "You''d rather redesign the actual experience of being there — the space, the flow, the small details that shape how it feels to walk through it.", "mappingRaw": "A: 0.70 | R: 0.30"}, {"optionIndex": 3, "optionText": "You''d rather reach out personally to specific clubs or student groups, building a relationship with them so they feel genuinely invited and involved, not just informed.", "mappingRaw": "S: 0.70 | E: 0.30"}]',
    updated_at = NOW(6)
WHERE question_id_code = 'UNI-PER-10';

-- ----------------------------------------------------------------------------
-- Repair UNI-PER-11 options_json (adds verified canonical RIASEC mappings)
-- ----------------------------------------------------------------------------
UPDATE questions
SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to gather more specific evidence about the finding first — testing it further, checking whether it holds up before drawing any real conclusions.", "mappingRaw": "I: 0.75 | C: 0.25"}, {"optionIndex": 1, "optionText": "You''d want to put together a clear proposal for what should happen next, and pitch it to whoever would need to approve or support pursuing it.", "mappingRaw": "E: 0.75 | A: 0.25"}, {"optionIndex": 2, "optionText": "You''d rather explore what else this finding might connect to or explain, asking bigger questions about what it could actually mean beyond this one project.", "mappingRaw": "I: 0.70 | A: 0.30"}, {"optionIndex": 3, "optionText": "You''d rather just start moving on it directly — pulling the team together to actually pursue it now, rather than waiting on approval first.", "mappingRaw": "E: 0.75 | S: 0.25"}]',
    updated_at = NOW(6)
WHERE question_id_code = 'UNI-PER-11';

-- ----------------------------------------------------------------------------
-- Repair UNI-PER-12 options_json (adds verified canonical RIASEC mappings)
-- ----------------------------------------------------------------------------
UPDATE questions
SET options_json = '[{"optionIndex": 0, "optionText": "You''d want to personally follow up with students whose requests seem to have fallen through the cracks, making sure each one actually gets resolved.", "mappingRaw": "S: 0.75 | E: 0.25"}, {"optionIndex": 1, "optionText": "You''d want to set up a single, clear way for all requests to come in, so nothing gets lost between email, social media, and in-person asks.", "mappingRaw": "C: 0.75 | R: 0.25"}, {"optionIndex": 2, "optionText": "You''d rather build a simple way to track every request''s status, so it''s always clear what''s been handled and what''s still waiting.", "mappingRaw": "C: 0.70 | I: 0.30"}, {"optionIndex": 3, "optionText": "You''d rather work directly with the people handling requests, helping them get better at actually listening to and addressing what each student specifically needs.", "mappingRaw": "S: 0.70 | A: 0.30"}]',
    updated_at = NOW(6)
WHERE question_id_code = 'UNI-PER-12';

-- ----------------------------------------------------------------------------
-- Repair UNI-MR-01 options_json (removes malformed escaped double quotes)
-- ----------------------------------------------------------------------------
UPDATE questions
SET options_json = '[{"optionIndex": 0, "optionText": "I have a specific career path in mind and I''m here to find roles that match it.", "mappingRaw": "HIGH_CLARITY_SPECIFIC"}, {"optionIndex": 1, "optionText": "I''ve narrowed it down to a couple of distinct fields and I''m actively comparing them.", "mappingRaw": "MODERATE_CLARITY_NARROWED"}, {"optionIndex": 2, "optionText": "I have a broad sense of my interests, but I''m exploring all open opportunities.", "mappingRaw": "BROAD_CLARITY_EXPLORATORY"}, {"optionIndex": 3, "optionText": "I''m keeping my options completely open and seeing what catches my attention.", "mappingRaw": "LOW_CLARITY_OPEN"}]',
    updated_at = NOW(6)
WHERE question_id_code = 'UNI-MR-01';
