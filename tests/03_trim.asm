# Normal: trim subtracts two registers (12 - 8).
patch $t0,12
patch $t1,8
trim $t2,$t0,$t1
announce $t2
close
