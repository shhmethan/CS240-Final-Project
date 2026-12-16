# Runtime error: sound memory addresses must be multiples of 4.
patch $s0,0
patch $t0,10
archive $t0,2($s0)
close
