# Logic modules (dates.js, ics.js, search.js, content.js) — read the files for exact signatures

- Vocabularies (FACT_CATEGORIES, SENTIMENTS, PLACE_KINDS, DATE_KINDS, GIFT_STATUSES, PLAN_TYPES, SIZE_FIELDS,
  LOVE_LANGUAGE_TYPES) live in model.js. content.js adds FACT_PLACEHOLDERS, GIFT_CATEGORIES, LOVE_LANGUAGES
  ({id,label,line,ideas[3]}), OCCASIONS, RELATIONS, MOODS, BUDGET_LEVELS, IDEA_WHERE/WHEN/SEASONS/DURATIONS.
- Icons are PascalCase Lucide names that exist in icons.js (NOA_LOGIC_ICONS; a test enforces it).

## dates.js
isoParse/isoValid/isoMake/isoToday/isoAddDays/isoAddMonths, daysBetween(a,b)=b−a, nextOccurrence(date,
recurring='yearly', from) (Feb 29 → Feb 28), occurrencesBetween, heCount(n,unit), heAnd, formatCount,
countdownText(days,{precise,prefix:'עוד'}) (היום/מחר/מחרתיים/בעוד 3 ימים/בעוד שבוע…), relativePast (אתמול/שלשום/
לפני שבוע…), relativeText, age, togetherBreakdown(from,to) → {years,months,days,totalDays,text,short},
milestones(together,from,horizon), monthiversaries, formatDate(iso,'short'|'year'|'long'|'full'|'weekday'|'month'|
'numeric'|'auto'), monthName, weekdayShort, weekdayName, hebrewDate(iso) → "ז׳ בחשוון תשפ״ז"|null, holidays(fromYear,
toYear) (valentine, tubeav, roshhashana, hanukkah, purim, pesach, shavuot), upcoming(data,from,horizon,{holidays,
milestones,people,tasks,overdue,limit}) → [{key,date,daysLeft,title,subtitle,kind,icon,source:{type,id},hebrew,
remindDays,recurring,turns?,...}], dueReminders(data,today) → items with reminder:'today'|'ahead' and text.

## ics.js
buildICS(data,{from,includeHolidays,includeMilestones=true,now,alarmHour,holidayYears=3,milestoneYears=5,calName}).
Pass {alarmHour: data.prefs.notifyHour ?? 9} from the UI (otherwise -P{n}D fires at midnight). icsFileName(today).
Feb 29 recurring → RRULE BYMONTH=2;BYMONTHDAY=-1.

## search.js
normalize, searchAll(data,q,{limit,sections}) → [{section,sectionLabel,id,title,subtitle,score,route}] with routes
like her/fact/<id>, places/place/<id>, groupResults, highlightParts.

## content.js
DATE_IDEAS (81) {id,title,text,budget,where,when,season,minutes,tags,area}, GESTURES (65) {id,text,effort},
QUESTIONS (84) {id,level,text,category?}, QUESTION_LEVELS, THIRTY_SIX (36) {id,n,set,text} + THIRTY_SIX_INTRO,
GIFT_PROMPTS (52) {id,title,text,category,budget,needs}, pickDaily(list,iso,salt,{exclude,skip}),
randomPick(list,filter,rng), contentFilter, seededRandom, seasonOf, gestureOfDay(data,today,skip),
nextQuestion(data,level|'thirtysix',rng), giftSuggestions(data,{limit,category,maxBudget}) →
[{prompt,facts,size,places,score,hint}], giftNeedsHint(prompt).
