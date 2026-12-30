"""Exercise privacy guards against in-memory changes to the current app."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET

from android_security import A, CONFIG, PACKAGE, check_config, check_manifest

MAIN = Path("app/src/main")


class SecurityTests(unittest.TestCase):
    def setUp(self):
        self.root = ET.parse(MAIN / "AndroidManifest.xml").getroot()
        self.app = self.root.find("application")
        self.config = ET.parse(MAIN / "res/xml" / (CONFIG + ".xml")).getroot()

    def test_scoped_permission(self):
        ET.SubElement(self.root, "uses-permission-sdk-23", {A + "name": "android.permission.INTERNET"})
        self.assertRaisesRegex(ValueError, "Review permission", check_manifest, self.root, packaged=False)

    def test_alternate_service_config(self):
        self.app.find("service/meta-data").set(A + "resource", "@xml/other")
        self.assertRaisesRegex(ValueError, "metadata", check_manifest, self.root, packaged=False)

    def test_additional_export(self):
        ET.SubElement(self.app, "provider", {A + "exported": "true", A + "name": ".Other"})
        self.assertRaisesRegex(ValueError, "component export", check_manifest, self.root, packaged=False)

    def test_packaged_receiver_needs_dump_permission(self):
        self.root.set("package", PACKAGE)
        for tag in ("activity", "service"):
            node = self.app.find(tag)
            node.set(A + "name", PACKAGE + node.get(A + "name"))
        receiver = ET.SubElement(self.app, "receiver", {
            A + "exported": "true", A + "name": "androidx.profileinstaller.ProfileInstallReceiver",
            A + "permission": "android.permission.DUMP",
        })
        check_manifest(self.root, packaged=True)
        receiver.attrib.pop(A + "permission")
        self.assertRaisesRegex(ValueError, "binding", check_manifest, self.root, packaged=True)

    def test_weakened_permission(self):
        self.root.set("package", PACKAGE)
        ET.SubElement(self.root, "permission", {
            A + "name": PACKAGE + ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
            A + "protectionLevel": "normal",
        })
        self.assertRaisesRegex(ValueError, "signature", check_manifest, self.root, packaged=True)

    def test_unprotected_service(self):
        self.app.find("service").attrib.pop(A + "permission")
        self.assertRaisesRegex(ValueError, "binding", check_manifest, self.root, packaged=False)

    def test_expanded_access(self):
        for key, value in (("canTakeScreenshot", "true"), ("canPerformGestures", "true"),
                           ("accessibilityFlags", "flagRetrieveInteractiveWindows"),
                           ("accessibilityEventTypes", "typeAllMask")):
            with self.subTest(key=key):
                config = ET.fromstring(ET.tostring(self.config))
                config.set(A + key, value)
                self.assertRaises(ValueError, check_config, config)


if __name__ == "__main__":
    unittest.main()
