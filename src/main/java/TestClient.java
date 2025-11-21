import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class TestClient {
    public static void main(String[] args) {
        String host = "192.168.2.2";  // 라즈베리파이 IP
        int port = 9000;              // 서버 포트

        try (Socket socket = new Socket(host, port)) {
            System.out.println("서버에 연결됨!");

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            // 서버로부터 오는 메시지를 계속 출력
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("서버 → 클라이언트: " + line);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
