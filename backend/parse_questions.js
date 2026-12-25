const fs = require('fs');
const cheerio = require('cheerio');

const html = fs.readFileSync('C:\\Users\\rampa\\Downloads\\eduPath_Ai\\EduPath_AI_RIASEC_60_Questions_Reviewed.html', 'utf8');
const $ = cheerio.load(html);

const questions = [];
let currentCategory = '';

$('table').each((i, table) => {
    // Determine category from previous elements or headers in table
    const prevText = $(table).prev().text();
    if (prevText.includes('Realistic (R)')) currentCategory = 'R';
    else if (prevText.includes('Investigative (I)')) currentCategory = 'I';
    else if (prevText.includes('Artistic (A)')) currentCategory = 'A';
    else if (prevText.includes('Social (S)')) currentCategory = 'S';
    else if (prevText.includes('Enterprising (E)')) currentCategory = 'E';
    else if (prevText.includes('Conventional (C)')) currentCategory = 'C';

    $(table).find('tr').each((j, row) => {
        const cols = $(row).find('td');
        if (cols.length >= 2) {
            const numText = $(cols[0]).text().trim();
            let qText = $(cols[1]).text().trim();
            const num = parseInt(numText);
            
            // Clean up garbled em-dash from mammoth HTML
            qText = qText.replace(/â€”/g, '-').replace(/—/g, '-').replace(/\?\"/g, '-');
            
            if (!isNaN(num) && qText.length > 10) {
                questions.push({
                    id: num,
                    text: qText.replace(/'/g, "''"),
                    riasec: currentCategory
                });
            }
        }
    });
});

let sql = `-- ============================================================
-- EduPath AI - Official Reviewed Question Seed Data (60 Questions)
-- ============================================================

INSERT INTO questions
    (id, question_text, question_order, question_type, category, riasec_code, options_json, active, created_at, updated_at)
VALUES
`;

const optionsJson = `'[{"optionIndex": 0, "optionText": "Strongly Disagree"}, {"optionIndex": 1, "optionText": "Disagree"}, {"optionIndex": 2, "optionText": "Neutral"}, {"optionIndex": 3, "optionText": "Agree"}, {"optionIndex": 4, "optionText": "Strongly Agree"}]'`;

questions.forEach((q, i) => {
    sql += `    (${q.id}, '${q.text}', ${q.id}, 'SINGLE_CHOICE', 'INTEREST', '${q.riasec}', ${optionsJson}, 1, NOW(6), NOW(6))`;
    if (i < questions.length - 1) {
        sql += `,\n`;
    } else {
        sql += `\nON DUPLICATE KEY UPDATE \n    question_text = VALUES(question_text),\n    riasec_code = VALUES(riasec_code),\n    updated_at = NOW(6);\n`;
    }
});

fs.writeFileSync('C:\\Users\\rampa\\Downloads\\eduPath_Ai\\backend\\src\\main\\resources\\db\\seed\\R__seed_questions.sql', sql);
console.log('SQL generated successfully.');
