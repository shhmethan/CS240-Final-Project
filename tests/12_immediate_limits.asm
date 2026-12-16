# Edge case: the largest and smallest 16-bit immediates.
patch $t0,32767
announce $t0
patch $t1,-32768
announce $t1
boost $t2,$t0,$t1
announce $t2
close
