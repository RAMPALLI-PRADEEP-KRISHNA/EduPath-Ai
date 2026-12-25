const fs = require('fs');
let sql = fs.readFileSync('src/main/resources/db/seed/R__seed_questions.sql', 'utf8');
sql = sql.replace(/\?"/g, '-').replace(//g, '-');
fs.writeFileSync('src/main/resources/db/seed/R__seed_questions.sql', sql);
console.log('Fixed');
