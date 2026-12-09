adb exec-out screencap -p > "app/$1.png"
py -I -c "import sys;from PIL import Image;Image.open(sys.argv[1]).resize((360,800)).save('view.png')" "app/$1.png"
