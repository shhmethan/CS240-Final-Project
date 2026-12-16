# Runtime error: negative addresses are rejected.
patch $s0,0
recall $t0,-4($s0)
close
