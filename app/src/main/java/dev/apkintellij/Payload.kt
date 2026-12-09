package dev.apkintellij

/**
 * What this build of the app runs inside Linux. One code base makes two apps (Gradle flavors):
 *  - `intellij`: IntelliJ IDEA on an Xvnc desktop, installed from a JetBrains-style .tar.gz.
 *  - `holycart`: the Holy Cart OS (Android) in a QEMU virtual machine, installed from a
 *    holycart-vm-*.tar bundle made by `aosp/scripts/package-vm.sh` in TheMasihZn/os.
 * Both share the proot runtime, the installer, the noVNC viewer and the key bar.
 */
object Payload {
  val isHolyCart = BuildConfig.PAYLOAD == "holycart"

  /** Shown in the UI: "Start <name>", "<name> is running". */
  val name: String = BuildConfig.PAYLOAD_NAME

  /** Where the payload is unpacked, relative to the rootfs. */
  val dir: String = BuildConfig.PAYLOAD_DIR

  /** A file every valid payload archive has, relative to [dir]. */
  val check: String = BuildConfig.PAYLOAD_CHECK

  /** A file every valid Linux image for this app has, relative to the rootfs (checked with lstat). */
  val imageCheck: String = BuildConfig.IMAGE_CHECK

  /** Script in the overlay that Linux runs on start. */
  val startScript = if (isHolyCart) "/opt/apkintellij/start-holycart.sh" else "/opt/apkintellij/start.sh"

  /** Folder on shared storage that is searched for archives, next to Download. */
  val folder = if (isHolyCart) "HolyCart" else "APKintellij"

  val imagePattern = Regex(BuildConfig.IMAGE_PATTERN)
  val payloadPattern = Regex(BuildConfig.PAYLOAD_PATTERN)

  /** The setup screen's heading for step 2. */
  val payloadTitle = if (isHolyCart) "Holy Cart OS virtual machine (holycart-vm-*.tar)" else "IntelliJ IDEA (Linux ARM64 .tar.gz)"

  val setupHelp = if (isHolyCart) {
    "The Linux image and the Holy Cart OS virtual machine are installed from files you keep anywhere on the " +
      "phone, SD card or USB drive, so updating the app never copies them again. Files named " +
      "holycart-linux-*.tar.xz and holycart-vm-*.tar in Download or a HolyCart folder are found automatically.\n\n" +
      "The phone runs Holy Cart without hardware virtualization, so the first boot takes several minutes " +
      "and the screen is slower than a real phone."
  } else {
    "Linux and IntelliJ are installed from files you keep anywhere on the phone, SD card or USB drive, " +
      "so updating the app never downloads them again. Get both from this project's GitHub Releases. " +
      "Files named apkintellij-linux-*.tar.xz and ideaIC-*-aarch64.tar.gz in Download or an " +
      "APKintellij folder are found automatically."
  }

  /**
   * The viewer page. Holy Cart's screen size is set by the virtual phone, so the viewer scales
   * it to the window instead of resizing the remote desktop.
   */
  val viewerUrl = "http://127.0.0.1:${Linux.VIEWER_PORT}/viewer.html" + if (isHolyCart) "?fixed=1" else ""
}
