# Quick demo (from Module 2): configure seven channels, total the mix, mask it, and subtract a group

patch $s0,0

# Configure seven channels
patch $t0,1
gain $t0,80
mute $t0,0
patch $t1,80
archive $t1,0($s0)

patch $t0,2
gain $t0,70
mute $t0,0
patch $t2,70
archive $t2,4($s0)

patch $t0,3
gain $t0,60
mute $t0,0
patch $t3,60
archive $t3,8($s0)

patch $t0,4
gain $t0,50
mute $t0,0
patch $t4,50
archive $t4,12($s0)

patch $t0,5
gain $t0,40
mute $t0,0
patch $t5,40
archive $t5,16($s0)

patch $t0,6
gain $t0,30
mute $t0,1
patch $t6,30
archive $t6,20($s0)

patch $t0,7
gain $t0,20
mute $t0,0
patch $t7,20
archive $t7,24($s0)

# Recall all saved values
recall $t1,0($s0)
recall $t2,4($s0)
recall $t3,8($s0)
recall $t4,12($s0)
recall $t5,16($s0)
recall $t6,20($s0)
recall $t7,24($s0)

# Calculate the total mix
boost $t8,$t1,$t2
boost $t9,$t3,$t4
boost $s1,$t5,$t6
boost $s2,$s1,$t7
boost $s3,$t8,$t9
boost $s4,$s3,$s2

announce $s4

# Verify that the total is 350
patch $s5,350
sync $s4,$s5,mix_passed
cue mix_failed

mix_passed:

# Apply a bitwise mask: 350 AND 255 = 94
patch $s6,255
solo $s7,$s4,$s6
announce $s7

# Remove the last group: 350 - 90 = 260
trim $s4,$s4,$s2
archive $s4,28($s0)
recall $t0,28($s0)
announce $t0
cue soundcheck_complete

mix_failed:
patch $t0,0
announce $t0

soundcheck_complete:
close
