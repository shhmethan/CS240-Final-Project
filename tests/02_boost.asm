# Normal: boost adds two registers (12 + 8).
patch $t0,12
patch $t1,8
boost $t2,$t0,$t1
announce $t2
close
