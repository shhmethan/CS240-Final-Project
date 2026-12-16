# Normal: gain and mute update a channel and report it.
patch $t0,2
gain $t0,75
mute $t0,1
mute $t0,0
close
