# Runtime error: trim detects signed overflow (-2^31 - 1).
patch $t0,16384
boost $t0,$t0,$t0
boost $t0,$t0,$t0
boost $t0,$t0,$t0
boost $t0,$t0,$t0
boost $t0,$t0,$t0
boost $t0,$t0,$t0
boost $t0,$t0,$t0
boost $t0,$t0,$t0
boost $t0,$t0,$t0
boost $t0,$t0,$t0
boost $t0,$t0,$t0
boost $t0,$t0,$t0
boost $t0,$t0,$t0
boost $t0,$t0,$t0
boost $t0,$t0,$t0
boost $t0,$t0,$t0
trim $t1,$zero,$t0
trim $t2,$t1,$t0
announce $t2
patch $t3,1
trim $t4,$t2,$t3
close
