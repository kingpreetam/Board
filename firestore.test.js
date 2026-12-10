const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_preetam_uid";
const ADMIN_EMAIL = "preetambadiger265@gmail.com";
const STUDENT_UID = "student_rahul_uid";
const STUDENT_EMAIL = "student.rahul@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function futureDate(offsetMs = 60000) {
  return new Date(Date.now() + offsetMs);
}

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

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedUnverifiedAdminContext() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

function studentContext() {
  return testEnv.authenticatedContext(STUDENT_UID, {
    email: STUDENT_EMAIL,
    email_verified: true,
  });
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("model_papers").where("publication_status", "==", "PUBLISHED").get());
  await assertFails(db.collection("lba_materials").where("publication_status", "==", "PUBLISHED").get());
  await assertFails(db.collection("pyq_papers").where("publication_status", "==", "PUBLISHED").get());
  await assertFails(db.collection("chapters").where("publication_status", "==", "PUBLISHED").get());
  await assertFails(db.collection("upload_audit_logs").get());
  await assertFails(
    db.collection("model_papers").doc("mp_1").set({
      paper_number: 1,
      subject: "MATHEMATICS",
      title: "Unauth Paper",
      academic_year: "2026-2027",
      pdf_url: "https://example.com/mp1.pdf",
      description: "Test",
      publication_status: "PUBLISHED",
      uploaded_by_uid: "anon",
      upload_date: pastDate(),
      updated_at: pastDate(),
    })
  );
});

test("Email spoofing attack with email_verified=false is strictly rejected", async () => {
  const spoofDb = spoofedUnverifiedAdminContext().firestore();
  await assertFails(
    spoofDb.collection("model_papers").doc("mp_spoof").set({
      paper_number: 1,
      subject: "MATHEMATICS",
      title: "Spoof Paper",
      academic_year: "2026-2027",
      pdf_url: "https://example.com/spoof.pdf",
      description: "Spoof",
      publication_status: "DRAFT",
      uploaded_by_uid: "spoof_uid",
      upload_date: pastDate(),
      updated_at: pastDate(),
    })
  );
  await assertFails(spoofDb.collection("upload_audit_logs").get());
});

test("Super Admin can create, update, publish, archive, and delete model papers; shadow fields and invalid publishes fail", async () => {
  const db = adminContext().firestore();
  const created = pastDate(10000);

  // Create DRAFT model paper without PDF URL yet
  await assertSucceeds(
    db.collection("model_papers").doc("mp_math_1").set({
      paper_number: 1,
      subject: "MATHEMATICS",
      title: "SSLC Mathematics Model Paper 1",
      academic_year: "2026-2027",
      pdf_url: "",
      description: "KSEAB 2026-27 Blueprint",
      publication_status: "DRAFT",
      uploaded_by_uid: ADMIN_UID,
      upload_date: created,
      updated_at: created,
    })
  );

  // Reject publishing a model paper without a real HTTPS PDF URL
  await assertFails(
    db.collection("model_papers").doc("mp_math_1").update({
      publication_status: "PUBLISHED",
      updated_at: pastDate(1000),
    })
  );

  // Attach verified HTTPS PDF URL and publish
  await assertSucceeds(
    db.collection("model_papers").doc("mp_math_1").update({
      pdf_url: "https://firebasestorage.googleapis.com/v0/b/test/o/mp1.pdf",
      file_name: "math_model_1.pdf",
      file_size_bytes: 512000,
      publication_status: "PUBLISHED",
      updated_at: pastDate(1000),
    })
  );

  // Reject immutable field modification (upload_date or uploaded_by_uid)
  await assertFails(
    db.collection("model_papers").doc("mp_math_1").update({
      upload_date: pastDate(500),
      updated_at: pastDate(500),
    })
  );

  // Reject shadow field injection & @DocumentId key
  await assertFails(
    db.collection("model_papers").doc("mp_shadow").set({
      id: "mp_shadow",
      paper_number: 2,
      subject: "SCIENCE",
      title: "Shadow Test",
      academic_year: "2026-2027",
      pdf_url: "https://example.com/s.pdf",
      description: "Test",
      publication_status: "DRAFT",
      uploaded_by_uid: ADMIN_UID,
      upload_date: created,
      updated_at: created,
    })
  );

  // Reject tampered future timestamp
  await assertFails(
    db.collection("model_papers").doc("mp_future").set({
      paper_number: 3,
      subject: "SCIENCE",
      title: "Future Test",
      academic_year: "2026-2027",
      pdf_url: "https://example.com/s.pdf",
      description: "Test",
      publication_status: "DRAFT",
      uploaded_by_uid: ADMIN_UID,
      upload_date: futureDate(),
      updated_at: futureDate(),
    })
  );

  // Admin can list all docs regardless of status
  await assertSucceeds(db.collection("model_papers").get());

  // Admin can delete
  await assertSucceeds(db.collection("model_papers").doc("mp_math_1").delete());
});

test("Students can ONLY read PUBLISHED documents via filtered queries, and NEVER read DRAFT/ARCHIVED or write", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("model_papers").doc("mp_pub").set({
      paper_number: 1,
      subject: "MATHEMATICS",
      title: "Published Math Model Paper 1",
      academic_year: "2026-2027",
      pdf_url: "https://example.com/mp1.pdf",
      description: "Official Blueprint",
      publication_status: "PUBLISHED",
      uploaded_by_uid: ADMIN_UID,
      upload_date: pastDate(10000),
      updated_at: pastDate(10000),
    });
    await db.collection("model_papers").doc("mp_draft").set({
      paper_number: 2,
      subject: "MATHEMATICS",
      title: "Draft Math Model Paper 2",
      academic_year: "2026-2027",
      pdf_url: "",
      description: "Draft",
      publication_status: "DRAFT",
      uploaded_by_uid: ADMIN_UID,
      upload_date: pastDate(10000),
      updated_at: pastDate(10000),
    });
  });

  const studentDb = studentContext().firestore();

  // Filtered query for PUBLISHED succeeds
  await assertSucceeds(
    studentDb.collection("model_papers").where("publication_status", "==", "PUBLISHED").get()
  );

  // Direct get of PUBLISHED succeeds
  await assertSucceeds(studentDb.collection("model_papers").doc("mp_pub").get());

  // Direct get of DRAFT fails
  await assertFails(studentDb.collection("model_papers").doc("mp_draft").get());

  // Unfiltered list query by student fails (rules enforce publication_status)
  await assertFails(studentDb.collection("model_papers").get());

  // Student write / update / delete strictly denied
  await assertFails(
    studentDb.collection("model_papers").doc("mp_pub").update({
      title: "Hacked",
      updated_at: pastDate(1000),
    })
  );
  await assertFails(studentDb.collection("model_papers").doc("mp_pub").delete());
});

test("LBA materials, PYQ papers, and Chapters CRUD & Student published read alignment", async () => {
  const adminDb = adminContext().firestore();
  const studentDb = studentContext().firestore();
  const now = pastDate(5000);

  await assertSucceeds(
    adminDb.collection("lba_materials").doc("lba_math_1").set({
      subject: "MATHEMATICS",
      chapter_id: "math_ch_01",
      chapter_number: 1,
      chapter_name: "Real Numbers",
      title: "Real Numbers LBA Set 1",
      pdf_url: "https://example.com/lba1.pdf",
      questions_text: "1. Prove sqrt(2) is irrational.",
      answers_text: "Proof by contradiction...",
      mcqs_text: "HCF(12, 18) = 6",
      explanations_text: "Use Fundamental Theorem of Arithmetic.",
      publication_status: "PUBLISHED",
      uploaded_by_uid: ADMIN_UID,
      upload_date: now,
      updated_at: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("pyq_papers").doc("pyq_sci_2025").set({
      subject: "SCIENCE",
      examination_year: 2025,
      medium: "English",
      title: "Karnataka SSLC Science 2025 Annual Paper",
      pdf_url: "https://example.com/pyq_sci_2025.pdf",
      solutions_text: "Step-by-step official KSEAB marking scheme.",
      publication_status: "PUBLISHED",
      uploaded_by_uid: ADMIN_UID,
      upload_date: now,
      updated_at: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("chapters").doc("ch_math_01").set({
      subject: "MATHEMATICS",
      chapter_number: 1,
      unit_group: "Number Systems",
      title: "Real Numbers",
      chapter_notes: "Fundamental Theorem of Arithmetic.",
      assigned_mcqs: "mcq_math_01",
      assigned_lba: "Prove irrationality of root 3",
      assigned_pyqs: "2025 Q12 (2 Marks)",
      publication_status: "PUBLISHED",
      uploaded_by_uid: ADMIN_UID,
      upload_date: now,
      updated_at: now,
    })
  );

  // Student filtered reads succeed
  await assertSucceeds(studentDb.collection("lba_materials").where("publication_status", "==", "PUBLISHED").get());
  await assertSucceeds(studentDb.collection("pyq_papers").where("publication_status", "==", "PUBLISHED").get());
  await assertSucceeds(studentDb.collection("chapters").where("publication_status", "==", "PUBLISHED").get());

  // Student unfiltered queries fail
  await assertFails(studentDb.collection("lba_materials").get());
  await assertFails(studentDb.collection("pyq_papers").get());
  await assertFails(studentDb.collection("chapters").get());
});

test("Audit logs are admin-create-only and strictly immutable; students cannot read or write", async () => {
  const adminDb = adminContext().firestore();
  const studentDb = studentContext().firestore();

  await assertSucceeds(
    adminDb.collection("upload_audit_logs").doc("log_1").set({
      action: "PUBLISH",
      collection_name: "model_papers",
      target_doc_id: "mp_math_1",
      admin_uid: ADMIN_UID,
      admin_email: ADMIN_EMAIL,
      status: "SUCCESS",
      details: "Published Model Paper 1",
      created_at: pastDate(2000),
    })
  );

  // Even admin cannot tamper with or delete audit logs
  await assertFails(
    adminDb.collection("upload_audit_logs").doc("log_1").update({ details: "Altered" })
  );
  await assertFails(adminDb.collection("upload_audit_logs").doc("log_1").delete());

  // Student cannot read or create audit logs
  await assertFails(studentDb.collection("upload_audit_logs").get());
  await assertFails(studentDb.collection("upload_audit_logs").doc("log_1").get());
});

test("Students cannot escalate privileges in admins collection", async () => {
  const studentDb = studentContext().firestore();
  await assertFails(
    studentDb.collection("admins").doc(STUDENT_UID).set({
      admin_name: "Hacker",
      email: STUDENT_EMAIL,
      role: "SUPER_ADMIN",
      active: true,
      created_at: pastDate(),
      updated_at: pastDate(),
    })
  );
});
