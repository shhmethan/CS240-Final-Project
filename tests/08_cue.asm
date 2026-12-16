# Normal: cue jumps over code.
cue second
patch $t0,0
announce $t0
cue done
second:
patch $t0,7
announce $t0
done:
close
