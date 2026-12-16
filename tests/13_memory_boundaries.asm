# Edge case: first and last words of sound memory, a negative offset,
# and a word that was never written (reads as 0).
patch $s0,0
patch $t0,11
archive $t0,0($s0)
patch $t1,22
archive $t1,4092($s0)
patch $s1,8
recall $t2,-8($s1)
announce $t2
recall $t3,4092($s0)
announce $t3
recall $t4,100($s0)
announce $t4
close
