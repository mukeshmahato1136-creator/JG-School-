const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const pastTime = (offsetMs = 5000) => new Date(Date.now() - offsetMs);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any JG School collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("attendance").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("homework").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("notices").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("notices").doc("n1").set({
      userId: ALICE_UID,
      title: "Fake",
      body: "Body",
      category: "GENERAL",
      author: "Admin",
      dateKey: "2026-12-26",
      pinned: false,
      read: false,
      createdAt: pastTime(),
      updatedAt: pastTime(),
    })
  );
});

test("Owner can manage profile, attendance, homework, notices, and rejects cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastTime(10000);

  // User Profile create & partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav Sharma",
      email: "aarav@example.com",
      studentClass: "Class 10",
      section: "A",
      rollNumber: "14",
      house: "Blue House",
      admissionNo: "JG-2026-104",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      section: "B",
      updatedAt: pastTime(1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ section: "C", updatedAt: pastTime(1000) }));

  // Attendance create, list, update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attendance").doc("att_1").set({
      userId: ALICE_UID,
      studentName: "Aarav Sharma",
      rollNumber: "14",
      dateKey: "2026-12-26",
      subject: "Mathematics",
      status: "PRESENT",
      note: "On time",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("attendance").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("attendance").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("attendance").doc("att_bad").set({
      id: "att_bad",
      userId: ALICE_UID,
      studentName: "Aarav",
      dateKey: "2026-12-26",
      status: "PRESENT",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("attendance").doc("att_1").update({
      createdAt: pastTime(500),
      updatedAt: pastTime(500),
    })
  );

  // Homework create & toggle completion
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("homework").doc("hw_1").set({
      userId: ALICE_UID,
      title: "Quadratic Equations Ex 4.2",
      subject: "Mathematics",
      description: "Solve questions 1 to 10 in notebook",
      dueDateKey: "2026-12-28",
      priority: "HIGH",
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("homework").doc("hw_1").update({
      completed: true,
      updatedAt: pastTime(1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("homework").doc("hw_bad_future").set({
      userId: ALICE_UID,
      title: "Future timestamp",
      subject: "Science",
      dueDateKey: "2026-12-28",
      priority: "LOW",
      completed: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: created,
    })
  );

  // Notice create & shadow field rejection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notices").doc("nt_1").set({
      userId: ALICE_UID,
      title: "Winter Vacation Circular",
      body: "School will remain closed from 1 Jan to 10 Jan.",
      category: "HOLIDAY",
      author: "Principal Office",
      dateKey: "2026-12-26",
      pinned: true,
      read: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notices").doc("nt_ghost").set({
      userId: ALICE_UID,
      title: "Shadow",
      body: "Attack",
      category: "GENERAL",
      author: "Attacker",
      dateKey: "2026-12-26",
      pinned: false,
      read: false,
      isAdmin: true,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Campus modules: students, timetable, exams, fees, leaves, teachers validate bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastTime(8000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").doc("st_1").set({
      userId: ALICE_UID,
      name: "Diya Verma",
      rollNumber: "01",
      studentClass: "Class 10",
      section: "A",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("timetable").doc("tt_1").set({
      userId: ALICE_UID,
      dayOfWeek: "MON",
      periodNumber: 1,
      subject: "Mathematics",
      teacherName: "Mr. R. K. Verma",
      startTime: "08:00 AM",
      endTime: "08:45 AM",
      room: "Room 204",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("exams").doc("ex_1").set({
      userId: ALICE_UID,
      term: "Mid Term",
      subject: "Science",
      marksObtained: 92,
      maxMarks: 100,
      grade: "A+",
      remark: "Excellent lab work",
      createdAt: created,
      updatedAt: created,
    })
  );
  // Reject marksObtained > maxMarks
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("exams").doc("ex_bad").set({
      userId: ALICE_UID,
      term: "Mid Term",
      subject: "Science",
      marksObtained: 120,
      maxMarks: 100,
      grade: "A+",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("fees").doc("fee_1").set({
      userId: ALICE_UID,
      title: "Quarter 3 Tuition Fee",
      term: "Oct - Dec 2026",
      amountInr: 8500,
      dueDateKey: "2026-12-30",
      status: "PENDING",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("leaves").doc("lv_1").set({
      userId: ALICE_UID,
      leaveType: "SICK",
      fromDateKey: "2026-12-27",
      toDateKey: "2026-12-28",
      reason: "Down with mild fever, resting at home.",
      status: "PENDING",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("teachers").doc("tr_1").set({
      userId: ALICE_UID,
      name: "Mrs. Sunita Nair",
      role: "Class Teacher",
      subject: "English",
      department: "Languages",
      phone: "+91 98765 43210",
      room: "Staff Room A",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject cross-user write even if userId matches attacker
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("fees").doc("fee_hack").set({
      userId: BOB_UID,
      title: "Hack",
      term: "Q3",
      amountInr: 100,
      dueDateKey: "2026-12-30",
      status: "PAID",
      createdAt: created,
      updatedAt: created,
    })
  );
});
