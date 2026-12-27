# Servidor de CuchitoGames (relay)

Lista las salas y reenvía los botones entre los dos jugadores de una sala. Se prueba con `npm install && npm test`.

## Subirlo a Oracle Cloud (Always Free)
1. Crea la máquina (Compute → Instances → Create): imagen **Ubuntu 22.04**, forma **VM.Standard.E2.1.Micro** o **Ampere A1**
   (la que diga "Always Free-eligible"), con IP pública. Descarga la llave SSH que te da.
2. En la red de la máquina (Networking → tu VCN → Security List → Add Ingress Rule): origen `0.0.0.0/0`, TCP, puerto `8080`.
3. Conéctate por SSH y ejecuta:
   ```
   sudo apt update && sudo apt install -y nodejs npm git
   sudo iptables -I INPUT -p tcp --dport 8080 -j ACCEPT && sudo netfilter-persistent save
   git clone https://github.com/DiegoCucho/Lemuroid.git --branch netplay --depth 1
   cd Lemuroid/server && npm install && npm test
   sudo cp cuchitogames-relay.service /etc/systemd/system/
   sudo systemctl enable --now cuchitogames-relay
   ```
4. Prueba desde el navegador del celular: `http://IP_PUBLICA:8080/rooms` debe mostrar `{"rooms":[]}`.
