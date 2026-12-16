# Normal: solo is bitwise AND (12 AND 10 = 8).
patch $t0,12
patch $t1,10
solo $t2,$t0,$t1
announce $t2
close
