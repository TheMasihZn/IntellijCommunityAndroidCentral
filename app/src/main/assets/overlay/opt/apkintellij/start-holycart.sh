#!/bin/bash
# Runs inside the proot Debian rootfs of the Holy Cart OS app. Started by LinuxService.
# Boots the Holy Cart OS (Android) virtual machine in QEMU with a software CPU, and serves its
# screen (QEMU's VNC server on 127.0.0.1:5901) to the app's viewer through websockify.
#
# The VM bundle in $VM_DIR comes from aosp/scripts/package-vm.sh in TheMasihZn/os:
#   qemu.args   one QEMU argument per line, with @VM@ @RUN@ @CPUS@ @MEMORY_MB@ @MAXMEM_MB@
#   vm.env      EXTRA_MB: RAM the pmem regions need above the guest RAM
#   disks/ bootloader pmem/
# The disks are written in place, so apps and settings in Holy Cart persist between starts.
set -u
VM_DIR="${VM_DIR:-/opt/holycart}"
RUN=/tmp/holycart
CPUS="${VM_CPUS:-4}"
MEMORY_MB="${VM_MEMORY_MB:-3072}"
EXTRA_MB=0
[ -f "$VM_DIR/vm.env" ] && . "$VM_DIR/vm.env"
MAXMEM_MB=$((MEMORY_MB + EXTRA_MB))
mkdir -p "$RUN"
rm -f "$RUN/monitor.sock"

echo "[holycart] starting the viewer bridge on 127.0.0.1:${VIEWER_PORT:-6080}"
ln -sfn /usr/share/novnc/core /opt/apkintellij/web/core
ln -sfn /usr/share/novnc/vendor /opt/apkintellij/web/vendor
websockify --web /opt/apkintellij/web "127.0.0.1:${VIEWER_PORT:-6080}" 127.0.0.1:5901 &

if [ ! -f "$VM_DIR/qemu.args" ]; then
  echo "[holycart] no VM installed in $VM_DIR (qemu.args missing)"
  exit 1
fi

mapfile -t ARGS < <(sed -e "s|@VM@|$VM_DIR|g" -e "s|@RUN@|$RUN|g" -e "s|@CPUS@|$CPUS|g" \
  -e "s|@MEMORY_MB@|$MEMORY_MB|g" -e "s|@MAXMEM_MB@|$MAXMEM_MB|g" "$VM_DIR/qemu.args")

# Powering Holy Cart off ends QEMU; start it again so the app always has a phone to show.
while true; do
  echo "[holycart] booting Holy Cart OS: $CPUS CPUs, $MEMORY_MB MB RAM (software CPU, first boot takes minutes)"
  qemu-system-aarch64 "${ARGS[@]}"
  echo "[holycart] QEMU exited with $?, starting again in 3s"
  sleep 3
done
