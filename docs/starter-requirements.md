Functional Requirements
- 
- Implement Enrollment, dropping, FIFO waitlist promotion for one course
- A learner can enrol only once
- When course is full, enrollers can join the waiting list
- If a seat opens, promote the earliest eligible owner

Prerequisites
- 
- use in-memory collections provided by Java
- Currently won't use any DB connections

Waitlist-Assumptions
- 
- ineligible learner is skipped

Non-Functional Requirements
- 
- Loggers
- Return errors in case of any issue.

Limitations
-
- Data is lost when application is restarted as its in-memory
- Only single course is supported so far, need to extend code for suppporting multiple courses.
- 