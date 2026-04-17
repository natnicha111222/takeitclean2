import { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.takeitclean.app',
  appName: 'Take It Clean',
  webDir: 'dist/take-it-clean-frontend/browser',
  server: {
    // ใช้ตอน dev เพื่อ live reload — เปลี่ยน IP เป็นเครื่องที่รัน ng serve
    // androidScheme: 'https',
    // url: 'http://192.168.1.x:4200',
    // cleartext: true,
  },
  android: {
    allowMixedContent: true,
  },
  ios: {
    contentInset: 'automatic',
  },
};

export default config;
