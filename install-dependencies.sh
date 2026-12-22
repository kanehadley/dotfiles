#! /bin/sh

# Fetch Tmux plugins.
git clone https://github.com/tmux-plugins/tpm ~/.tmux/plugins/tpm

# Install babashka.
mkdir -p ~/bin
curl -sLO https://raw.githubusercontent.com/babashka/babashka/master/install;
chmod +x install;
./install --dir "$HOME/bin" --static;
rm install;

# Install uv.
curl -LsSf https://astral.sh/uv/install.sh | sh;

