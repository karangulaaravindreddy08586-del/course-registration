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