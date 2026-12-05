import type {CapacitorConfig} from "@capacitor/cli";

const config:CapacitorConfig={
  appId:"com.piratecinema.app",
  appName:"Pirate Cinema",
  webDir:"dist-mobile",
  android:{allowMixedContent:true},
  plugins:{CapacitorHttp:{enabled:true},SystemBars:{style:"DARK"}},
};

export default config;
