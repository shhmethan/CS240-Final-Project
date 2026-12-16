# Normal: sync falls through when the registers differ.
patch $t0,5
patch $t1,6
sync $t0,$t1,equal
patch $t2,111
cue done
equal:
patch $t2,222
done:
announce $t2
close
