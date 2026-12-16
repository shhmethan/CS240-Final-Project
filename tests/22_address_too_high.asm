# Runtime error: address 4096 is past the end of sound memory.
patch $s0,4096
patch $t0,10
archive $t0,0($s0)
close
