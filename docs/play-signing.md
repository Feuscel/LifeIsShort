# How Play signing works

This is a preparation guide. Reading it or downloading the unsigned bundle creates no key and makes no Google Play changes.

## Three different jobs

1. **The Android App Bundle (.aab)** contains LIS. It is an input to Google Play. It cannot be installed directly on a phone.
2. **Your upload key** signs that file on your PC. Google checks the signature to confirm the upload came from you. The private key stays in an encrypted keystore on your computer. Its public certificate identifies it. If you lose your upload key, request an upload key reset in Play Console.
3. **Google’s app signing key** signs the APKs that Play builds for each device. Android uses this identity to accept future updates. For a fresh Play launch, the proposed setup is a new Google-generated key. Confirm the choice before enrollment. This key is different from the one used for GitHub APKs.

Use one Windows or Linux computer for signing and the Pixel for testing. A GitHub copy with a different signature cannot usually receive an in-place Play update. Prefer a clean test profile. Uninstalling LIS may remove preferences.

## Later, when ready to create the real key

Install a full JDK 25 from a trusted source. Use a private folder outside any Git repository, shared drive or automatically synchronized folder. In the preparation kit, extract the signing folder there. If building from source, copy `scripts/PlayUpload.java` and the verified unsigned AAB there. Review the helper before running it. It calls the JDK tools locally.

In PowerShell or a Linux terminal, open that folder. On Linux, run `umask 077` first. The following command **creates a real key**. Run it only once for a new upload identity. Skip it if an upload key already exists.

```text
java PlayUpload.java create
```

Generate a long random password in your password manager. Enter it when prompted, including when exporting the certificate. Keep the same password for subsequent signing prompts. Do not put it in a command, email or chat.

- **lis-upload.p12** contains the private upload key. Keep it private. Store it as an encrypted file attachment if your password manager supports that. Keep a second encrypted offline backup and confirm you can recover it.
- **lis-upload-certificate.pem** is the public certificate. Back it up alongside the keystore. Google may ask for it. Never send the .p12 file.
- To switch computers, securely restore the same files. Do not create a second key.

## Later, when ready to sign a verified build

Use the exact filename and SHA-256 from the trusted build handoff. Replace both placeholders below. The helper checks the input, signs a new copy and verifies the signer against the exported certificate. It never uploads anything.

```text
java PlayUpload.java sign FILE-UNSIGNED.aab EXPECTED_SHA256
```

A self-signed upload certificate is normal. Stop if verification fails. Check the printed fingerprint against the **upload** certificate in Play Console once registered. Only the verified **-PLAY.aab** goes into the internal testing draft. Do not upload a key, ZIP, unsigned bundle or old review build.

Review [Google’s signing guide](https://developer.android.com/studio/publish/app-signing) before enrollment. Creating a draft, rolling out to internal testers, starting closed testing and applying for production are separate decisions.
