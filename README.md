# Bug Swarm

An original space shooter for children's tablets: waves of space bugs fly in and gather at the top
of the screen, some swooping down at your ship; tilt the tablet to steer and hold a finger anywhere
to fire. Beetles take two hits, jellies split in two, fireflies drop power-ups (spread shot, rapid
fire, a shield bubble, a helper drone), and every fourth wave brings a bug queen. A ship that is hit
three times is towed away and brought back: there is no game over. No ads, no purchases, no network.

## Build and check

Needs Docker only.

    docker compose run --build --rm check

runs every check offline: format, lint (detekt and Android Lint), unit tests, licences, a release
build and its merged manifest. Other services: `plants` (each check's planted bug), `vulns`
(known vulnerabilities; needs a network), `ship-tests`, and `tools/emulator <scenario>` (a
headless Android 16 emulator; needs /dev/kvm).

## Play it on this computer

    tools/play            # the tablet as it was left, every app kept
    tools/play --clean    # a tablet fresh from the box

An emulated tablet shaped like hers (1920x1200 landscape, Android 16) opens in a window on this
X desktop, scaled to fit the screen, with the game built and installed: the mouse is her finger
(clicks tap; tilt needs a real tablet, or the emulator's sensor controls). It needs Docker, /dev/kvm and an X display; it changes nothing on
this machine. Its state lives in ~/.local/share/odclcslkrpb5k-android/tablet, shared with the
drawing app's tools/play.

## Configure

Nothing reads the environment. Device: Samsung Galaxy Tab A11+ (Android 16, 1920×1200, landscape).

## Install and operate

The release key is made once by a person with `tools/release/make-key`, kept outside every
repository and backed up offline in two places: a lost key means uninstalling the game, and the
best score, to update it. The same key signs the family's other games; `tools/release/sign` and `install`
build, sign and install with it. Installation steps follow the install rehearsal on the tablet.

Parent setup on the tablet: the first time the app opens full screen, Android shows a one-time
"Viewing full screen" notice; dismiss it with "Got it".
