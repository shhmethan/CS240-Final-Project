# Edge case: negative immediates, negative results, and AND with -1.
patch $t0,-100
announce $t0
patch $t1,5
patch $t2,8
trim $t3,$t1,$t2
announce $t3
patch $t4,-1
patch $t5,12
solo $t6,$t4,$t5
announce $t6
boost $t7,$t0,$t3
announce $t7
close
