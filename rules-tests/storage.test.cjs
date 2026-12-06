const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails
} = require("@firebase/rules-unit-testing");

const {
  doc,
  setDoc
} = require("firebase/firestore");

const {
  ref,
  uploadBytes,
  getBytes
} = require("firebase/storage");

const fs = require("fs");

(async () => {
  const env = await initializeTestEnvironment({
    projectId: "demo-shandilya-ci",
    firestore: {
      host: "127.0.0.1",
      port: 8080
    },
    storage: {
      rules: fs.readFileSync("../storage.rules", "utf8"),
      host: "127.0.0.1",
      port: 9199
    }
  });

  try {
    const image = new Uint8Array([1, 2, 3, 4]);

    const customerStorage =
      env.authenticatedContext("customer1").storage();

    await assertSucceeds(
      uploadBytes(
        ref(customerStorage, "customerProfiles/customer1/profile.jpg"),
        image,
        { contentType: "image/jpeg" }
      )
    );
    console.log("PASS: Customer can upload own photo");

    await assertFails(
      uploadBytes(
        ref(customerStorage, "customerProfiles/other/profile.jpg"),
        image,
        { contentType: "image/jpeg" }
      )
    );
    console.log("PASS: Customer cannot upload another user's photo");

    await env.withSecurityRulesDisabled(async context => {
      await setDoc(
        doc(context.firestore(), "users/pandit1"),
        { role: "pandit", approvalStatus: "approved" }
      );
      await setDoc(
        doc(context.firestore(), "users/pandit2"),
        { role: "pandit", approvalStatus: "rejected" }
      );
    });

    const panditStorage =
      env.authenticatedContext("pandit1").storage();

    await assertSucceeds(
      uploadBytes(
        ref(panditStorage, "panditProfiles/pandit1/profile.jpg"),
        image,
        { contentType: "image/jpeg" }
      )
    );
    console.log("PASS: Pandit can upload own photo");

    const anotherCustomer =
      env.authenticatedContext("customer2").storage();

    await assertSucceeds(
      getBytes(
        ref(anotherCustomer, "panditProfiles/pandit1/profile.jpg")
      )
    );
    console.log("PASS: Customer can read approved Pandit photo");

    await assertFails(
      getBytes(
        ref(anotherCustomer, "panditProfiles/pandit2/profile.jpg")
      )
    );
    console.log("PASS: Customer cannot read rejected Pandit's photo");

    await assertFails(
      getBytes(
        ref(anotherCustomer, "customerProfiles/customer1/profile.jpg")
      )
    );
    console.log("PASS: Customer cannot read another customer's photo");

  } finally {
    await env.cleanup();
  }
})().catch(error => {
  console.error("STORAGE TEST ERROR:", error);
  process.exit(1);
});
