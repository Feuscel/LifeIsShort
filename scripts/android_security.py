"""Review Android access changes in source and Gradle's combined manifests."""
from pathlib import Path
import xml.etree.ElementTree as ET

A = "{http://schemas.android.com/apk/res/android}"
PACKAGE = "dev.feuscel.lifeisshort"
BIND = "android.permission.BIND_ACCESSIBILITY_SERVICE"
CONFIG = "accessibility_service_config"


def require(condition, reason):
    if not condition:
        raise ValueError(reason)


def check_manifest(root, *, packaged):
    prefix = PACKAGE if packaged else ""
    if packaged:
        require(root.get("package") == PACKAGE, "Unexpected application ID")
    permission = PACKAGE + ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
    for item in root:
        if item.tag.startswith("uses-permission") or item.tag == "permission":
            name = item.get(A + "name")
            require(packaged and name == permission, f"Review permission {name}")
            if item.tag == "permission":
                require(item.get(A + "protectionLevel") == "signature",
                        "Receiver permission must require a matching signature")
            else:
                require(any(p.get(A + "name") == permission for p in root.findall("permission")),
                        "Missing declaration for receiver permission")

    expected = {
        ("activity", prefix + ".MainActivity"): None,
        ("service", prefix + ".ScrollBlockerService"): BIND,
    }
    if packaged:
        expected["receiver", "androidx.profileinstaller.ProfileInstallReceiver"] = "android.permission.DUMP"
    for node in root.findall("application/*"):
        if node.tag not in {"activity", "activity-alias", "receiver", "provider", "service"}:
            continue
        key = (node.tag, node.get(A + "name"))
        exported = node.get(A + "exported")
        if exported == "false":
            continue
        require(exported == "true" and key in expected, f"Review component export {key}")
        require(node.get(A + "permission") == expected.pop(key), f"Review binding for {key}")
        if node.tag == "service":
            configs = [m.get(A + "resource") for m in node.findall("meta-data")
                       if m.get(A + "name") == "android.accessibilityservice"]
            require(configs == ["@xml/" + CONFIG], "Review accessibility metadata")
    require(not any(tag in {"activity", "service"} for tag, _ in expected),
            "Missing exported launcher or accessibility service")


def check_config(config):
    require(config.tag == "accessibility-service", "Unexpected service configuration")
    events = {"typeWindowStateChanged", "typeWindowContentChanged", "typeViewSelected", "typeViewClicked"}
    flags = {"flagDefault", "flagReportViewIds"}
    for key, approved in [("accessibilityEventTypes", events), ("accessibilityFlags", flags)]:
        require(set(config.get(A + key, "").split("|")) == approved, f"Review {key}")
    require(config.get(A + "canRetrieveWindowContent") == "true", "Missing window access")
    allowed = {A + key for key in ("accessibilityEventTypes", "accessibilityFlags",
                                   "canRetrieveWindowContent", "accessibilityFeedbackType",
                                   "description", "notificationTimeout")}
    require(not config.attrib.keys() - allowed and not len(config),
            "Review new accessibility capabilities or settings")


if __name__ == "__main__":
    for variant in ("debug", "release"):
        folder = Path("app/build/intermediates/packaged_manifests") / variant
        files = list(folder.glob("*/AndroidManifest.xml"))
        require(len(files) == 1, f"Expected one packaged manifest in {folder}")
        check_manifest(ET.parse(files[0]).getroot(), packaged=True)
