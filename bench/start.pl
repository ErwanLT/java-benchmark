#!/usr/bin/env perl
# Lance la commande, attend que le port accepte une connexion TCP et affiche "<pid> <ms>".
# Un seul processus mesure le lancement et le poll : pas de coût de démarrage d'outil dans la mesure.
# Usage : bench/start.pl <port> <logfile> <commande...>
use strict;
use warnings;
use IO::Socket::INET;
use Time::HiRes qw(time sleep);

my ($port, $log, @cmd) = @ARGV;
my $start = time;
my $pid = fork();
die "fork: $!" unless defined $pid;
if ($pid == 0) {
    open(STDOUT, '>', $log) or die;
    open(STDERR, '>&', \*STDOUT) or die;
    exec(@cmd) or die "exec: $!";
}
my $deadline = $start + 60;
while (time < $deadline) {
    if (IO::Socket::INET->new(PeerAddr => '127.0.0.1', PeerPort => $port, Proto => 'tcp')) {
        printf "%d %.1f\n", $pid, (time - $start) * 1000;
        exit 0;
    }
    if (waitpid($pid, 1) == $pid) { print STDERR "le processus s'est arrêté\n"; exit 1; }
    sleep 0.002;
}
kill 'TERM', $pid;
exit 1;
